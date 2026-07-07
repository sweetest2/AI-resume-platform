package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sweettest2.airesumeplatform.entity.AnalysisReport;
import com.sweettest2.airesumeplatform.mapper.AnalysisReportMapper;
import com.sweettest2.airesumeplatform.service.AnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.sweettest2.airesumeplatform.config.RabbitMQConfig.ANALYSIS_EXCHANGE;

@Slf4j
@Service
public class AnalysisServiceImpl extends ServiceImpl<AnalysisReportMapper, AnalysisReport> implements AnalysisService {

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Override
    public void triggerAnalysis(Long userId, Long resumeId, Long jdId) {
        AnalysisReport report = new AnalysisReport();
        report.setUserId(userId);
        report.setResumeId(resumeId);
        report.setJdId(jdId);
        report.setStatus("generating");
        save(report);

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(ANALYSIS_EXCHANGE, "analysis", report.getId());
            log.info("已发送分析任务到MQ, reportId={}", report.getId());
        } else {
            log.warn("MQ未启用，分析任务仅保存记录, reportId={}", report.getId());
        }
    }

    @Override
    public AnalysisReport getReport(Long reportId) {
        return getById(reportId);
    }

    @Override
    public java.util.List<AnalysisReport> getMyReports(Long userId) {
        return list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<AnalysisReport>()
                        .eq(AnalysisReport::getUserId, userId)
                        .orderByDesc(AnalysisReport::getCreateTime));
    }

    @Override
    public Long generateReport(Long userId, Long resumeId, Long jdId) {
        AnalysisReport report = new AnalysisReport();
        report.setUserId(userId);
        report.setResumeId(resumeId);
        report.setJdId(jdId);
        report.setStatus("generating");
        save(report);

        if (rabbitTemplate != null) {
            rabbitTemplate.convertAndSend(ANALYSIS_EXCHANGE, "analysis", report.getId());
            log.info("已发送分析任务到MQ, reportId={}", report.getId());
        } else {
            log.warn("MQ未启用，分析任务仅保存记录, reportId={}", report.getId());
        }

        return report.getId();
    }
}
