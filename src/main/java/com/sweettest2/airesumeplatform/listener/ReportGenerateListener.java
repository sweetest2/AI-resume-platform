package com.sweettest2.airesumeplatform.listener;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.orchestrator.AgentOrchestrator;
import com.sweettest2.airesumeplatform.config.RabbitMQConfig;
import com.sweettest2.airesumeplatform.entity.AnalysisReport;
import com.sweettest2.airesumeplatform.entity.JobDescription;
import com.sweettest2.airesumeplatform.entity.Resume;
import com.sweettest2.airesumeplatform.mapper.AnalysisReportMapper;
import com.sweettest2.airesumeplatform.mapper.JobDescriptionMapper;
import com.sweettest2.airesumeplatform.mapper.ResumeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 异步报告生成
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "mq.enabled", havingValue = "true")
@RequiredArgsConstructor
public class ReportGenerateListener {

    private final AgentOrchestrator agentOrchestrator;
    private final AnalysisReportMapper reportMapper;
    private final ResumeMapper resumeMapper;
    private final JobDescriptionMapper jdMapper;

    @RabbitListener(queues = RabbitMQConfig.REPORT_QUEUE)
    public void onReportGenerate(Long reportId) {
        log.info("收到报告生成任务, reportId={}", reportId);

        AnalysisReport report = reportMapper.selectById(reportId);
        if (report == null) {
            log.error("报告不存在, reportId={}", reportId);
            return;
        }

        try {
            Resume resume = resumeMapper.selectById(report.getResumeId());
            JobDescription jd = jdMapper.selectById(report.getJdId());

            if (resume == null || jd == null) {
                log.error("关联的简历或JD不存在, resumeId={}, jdId={}",
                        report.getResumeId(), report.getJdId());
                report.setStatus("failed");
                reportMapper.updateById(report);
                return;
            }

            AgentContext result = agentOrchestrator.runFullPipeline(resume.getContent(), jd.getContent());

            report.setMatchScore(result.getMatchScore());
            report.setOptimizationSuggestions(result.getResumeDiagnosis());
            report.setJdAnalysis(result.getJdAnalysis());
            report.setReportContent(result.getOptimizedResume());
            report.setStatus("completed");
            reportMapper.updateById(report);

            log.info("报告生成完成, reportId={}", reportId);
        } catch (Exception e) {
            log.error("报告生成失败, reportId={}", reportId, e);
            report.setStatus("failed");
            reportMapper.updateById(report);
        }
    }
}
