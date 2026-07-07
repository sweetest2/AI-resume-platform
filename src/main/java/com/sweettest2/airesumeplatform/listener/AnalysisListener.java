package com.sweettest2.airesumeplatform.listener;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.context.GeneratedQuestion;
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
import org.springframework.util.StringUtils;

/**
 * 异步简历深度分析
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "mq.enabled", havingValue = "true")
@RequiredArgsConstructor
public class AnalysisListener {

    private final AgentOrchestrator agentOrchestrator;
    private final AnalysisReportMapper reportMapper;
    private final ResumeMapper resumeMapper;
    private final JobDescriptionMapper jdMapper;

    @RabbitListener(queues = RabbitMQConfig.ANALYSIS_QUEUE)
    public void onAnalysis(Long reportId) {
        log.info("收到分析任务, reportId={}", reportId);

        AnalysisReport report = reportMapper.selectById(reportId);
        if (report == null) {
            log.error("报告不存在, reportId={}", reportId);
            return;
        }

        try {
            Resume resume = resumeMapper.selectById(report.getResumeId());
            JobDescription jd = jdMapper.selectById(report.getJdId());

            AgentContext result = agentOrchestrator.runFullPipeline(resume.getContent(), jd.getContent());

            // 计算匹配分数
            Integer matchScore = calculateMatchScore(result.getJdAnalysis(), resume.getContent(), jd.getContent());
            result.setMatchScore(matchScore);

            // 设置各字段
            report.setMatchScore(matchScore);
            report.setOptimizationSuggestions(result.getResumeDiagnosis());
            report.setJdAnalysis(result.getJdAnalysis());
            report.setInterviewSummary(buildInterviewSummary(result));
            report.setReportContent(buildFullReportContent(result, jd.getJobTitle(), resume.getTitle()));
            report.setStatus("completed");
            reportMapper.updateById(report);

            log.info("分析完成, reportId={}, matchScore={}", reportId, matchScore);
        } catch (Exception e) {
            log.error("分析失败, reportId={}", reportId, e);
            report.setStatus("failed");
            reportMapper.updateById(report);
        }
    }

    /**
     * 计算简历与 JD 的匹配分数（0-100）
     */
    private Integer calculateMatchScore(String jdAnalysis, String resumeContent, String jdContent) {
        if (!StringUtils.hasText(jdAnalysis) || !StringUtils.hasText(resumeContent)) {
            return 0;
        }

        int score = 60; // 基础分

        // 从 JD 分析中提取关键词匹配度
        String jdLower = jdContent.toLowerCase();
        String resumeLower = resumeContent.toLowerCase();

        // 提取 JD 中的技术关键词并检查简历中是否包含
        String[] techKeywords = {"java", "python", "spring", "mysql", "redis", "docker",
                "kubernetes", "微服务", "分布式", "前端", "后端", "数据库", "算法",
                "机器学习", "深度学习", "nlp", "cv", "大模型", "llm", "rag"};

        int matchedCount = 0;
        int totalJdKeywords = 0;

        for (String keyword : techKeywords) {
            if (jdLower.contains(keyword)) {
                totalJdKeywords++;
                if (resumeLower.contains(keyword)) {
                    matchedCount++;
                }
            }
        }

        if (totalJdKeywords > 0) {
            double matchRatio = (double) matchedCount / totalJdKeywords;
            score = (int) (50 + matchRatio * 50); // 50-100 分
        }

        // 简历长度加成（太短扣分）
        if (resumeContent.length() < 500) {
            score = Math.max(0, score - 10);
        }

        return Math.min(100, Math.max(0, score));
    }

    /**
     * 构建面试总结
     */
    private String buildInterviewSummary(AgentContext ctx) {
        if (ctx.getInterviewQuestions() == null || ctx.getInterviewQuestions().isEmpty()) {
            return "未生成面试题";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("共生成 ").append(ctx.getInterviewQuestions().size()).append(" 道面试题：\n\n");

        int techCount = 0;
        int behavioralCount = 0;

        for (int i = 0; i < ctx.getInterviewQuestions().size(); i++) {
            GeneratedQuestion q = ctx.getInterviewQuestions().get(i);
            sb.append(i + 1).append(". ");

            if ("technical".equalsIgnoreCase(q.getType())) {
                sb.append("[技术题] ");
                techCount++;
            } else if ("behavioral".equalsIgnoreCase(q.getType())) {
                sb.append("[行为题] ");
                behavioralCount++;
            } else {
                sb.append("[综合题] ");
            }

            sb.append(q.getQuestion());

            if (StringUtils.hasText(q.getDifficulty())) {
                sb.append(" (难度: ").append(q.getDifficulty()).append(")");
            }

            sb.append("\n");
        }

        sb.append("\n题型分布：技术题 ").append(techCount)
                .append(" 道，行为题 ").append(behavioralCount).append(" 道");

        return sb.toString();
    }

    /**
     * 构建完整的综合报告内容（Markdown 格式）
     */
    private String buildFullReportContent(AgentContext ctx, String jobTitle, String resumeTitle) {
        StringBuilder report = new StringBuilder();

        report.append("# 综合分析报告\n\n");

        // 基本信息
        report.append("## 基本信息\n\n");
        if (StringUtils.hasText(jobTitle)) {
            report.append("- **目标岗位**: ").append(jobTitle).append("\n");
        }
        if (StringUtils.hasText(resumeTitle)) {
            report.append("- **简历名称**: ").append(resumeTitle).append("\n");
        }
        if (ctx.getMatchScore() != null) {
            report.append("- **匹配度评分**: ").append(ctx.getMatchScore()).append("/100\n");
        }
        report.append("\n");

        // JD 分析
        if (StringUtils.hasText(ctx.getJdAnalysis())) {
            report.append("## 岗位分析\n\n");
            report.append(ctx.getJdAnalysis()).append("\n\n");
        }

        // 简历诊断
        if (StringUtils.hasText(ctx.getResumeDiagnosis())) {
            report.append("## 简历诊断\n\n");
            report.append(ctx.getResumeDiagnosis()).append("\n\n");
        }

        // 优化建议
        if (StringUtils.hasText(ctx.getOptimizedResume())) {
            report.append("## 优化后简历\n\n");
            report.append(ctx.getOptimizedResume()).append("\n\n");
        }

        // 面试总结
        report.append("## 面试准备\n\n");
        report.append(buildInterviewSummary(ctx)).append("\n\n");

        // 总结
        report.append("## 总结与建议\n\n");
        if (ctx.getMatchScore() != null) {
            if (ctx.getMatchScore() >= 80) {
                report.append("您的简历与目标岗位匹配度较高，建议重点准备面试环节。");
            } else if (ctx.getMatchScore() >= 60) {
                report.append("您的简历与岗位有一定匹配度，建议根据诊断结果优化简历，突出相关经验。");
            } else {
                report.append("您的简历与岗位匹配度较低，建议针对性补充相关技能和项目经验。");
            }
        }
        report.append("\n");

        return report.toString();
    }
}
