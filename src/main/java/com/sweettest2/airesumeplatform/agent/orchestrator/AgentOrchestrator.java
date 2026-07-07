package com.sweettest2.airesumeplatform.agent.orchestrator;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.node.EvaluationAgent;
import com.sweettest2.airesumeplatform.agent.node.InterviewAgent;
import com.sweettest2.airesumeplatform.agent.node.JdAnalysisAgent;
import com.sweettest2.airesumeplatform.agent.node.ResumeAgent;
import com.sweettest2.airesumeplatform.entity.JobDescription;
import com.sweettest2.airesumeplatform.entity.Resume;
import com.sweettest2.airesumeplatform.service.JdService;
import com.sweettest2.airesumeplatform.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Agent编排器：按顺序执行各Agent节点
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentOrchestrator {

    private final JdAnalysisAgent jdAnalysisAgent;
    private final ResumeAgent resumeAgent;
    private final InterviewAgent interviewAgent;
    private final EvaluationAgent evaluationAgent;
    private final JdService jdService;
    private final ResumeService resumeService;

    /**
     * 完整流程：JD分析 → 简历诊断 → 简历优化 → 生成面试题
     */
    public AgentContext runFullPipeline(String resumeText, String jdText) {
        log.info("========== Agent Pipeline Start ==========");

        AgentContext ctx = new AgentContext();
        ctx.setResumeText(resumeText);
        ctx.setJdText(jdText);

        // Step 1: JD分析
        log.info("[Step 1/4] JD分析");
        jdAnalysisAgent.execute(ctx);

        // Step 2+3: 简历诊断 + 优化
        log.info("[Step 2/4] 简历诊断 + 优化");
        resumeAgent.execute(ctx);

        // Step 4: 生成面试题
        log.info("[Step 3/4] 生成面试题");
        interviewAgent.execute(ctx);

        log.info("========== Agent Pipeline End ==========");
        return ctx;
    }

    /**
     * 单独评估面试回答
     */
    public String evaluateAnswer(String question, String answer, List<String> expectedPoints) {
        return evaluationAgent.evaluateSingle(question, answer, expectedPoints);
    }

    /**
     * 仅执行JD分析
     */
    public String analyzeJdOnly(String jdText) {
        AgentContext ctx = new AgentContext();
        ctx.setJdText(jdText);
        jdAnalysisAgent.execute(ctx);
        return ctx.getJdAnalysis();
    }

    /**
     * 仅执行简历诊断
     */
    public String diagnoseResumeOnly(String resumeText, String jdText, String jdAnalysis) {
        AgentContext ctx = new AgentContext();
        ctx.setResumeText(resumeText);
        ctx.setJdText(jdText);
        ctx.setJdAnalysis(jdAnalysis);
        resumeAgent.execute(ctx);
        return ctx.getResumeDiagnosis();
    }

    /**
     * 仅执行简历优化
     */
    public String optimizeResumeOnly(String resumeText, String jdText) {
        AgentContext ctx = new AgentContext();
        ctx.setResumeText(resumeText);
        ctx.setJdText(jdText);
        resumeAgent.execute(ctx);
        return ctx.getOptimizedResume();
    }

    /**
     * 仅生成面试题
     */
    public AgentContext generateQuestionsOnly(String resumeText, String jdText) {
        AgentContext ctx = new AgentContext();
        ctx.setResumeText(resumeText);
        ctx.setJdText(jdText);
        interviewAgent.execute(ctx);
        return ctx;
    }

    /**
     * 将 Agent 结果持久化到业务表
     * - JD 分析结果 → JobDescription.parsedData
     * - 优化后简历 → Resume 新版本
     */
    public void persistAgentResults(Long resumeId, Long jdId, AgentContext ctx) {
        // 保存 JD 分析结果到 JobDescription.parsedData
        if (jdId != null && StringUtils.hasText(ctx.getJdAnalysis())) {
            try {
                JobDescription jd = jdService.getJdById(jdId);
                if (jd != null) {
                    jd.setParsedData(ctx.getJdAnalysis());
                    jdService.updateById(jd);
                    log.info("JD 分析结果已持久化, jdId={}", jdId);
                }
            } catch (Exception e) {
                log.warn("持久化 JD 分析结果失败, jdId={}: {}", jdId, e.getMessage());
            }
        }

        // 保存优化后的简历为新版本
        if (resumeId != null && StringUtils.hasText(ctx.getOptimizedResume())) {
            try {
                resumeService.saveOptimizedVersion(resumeId, ctx.getOptimizedResume());
                log.info("优化简历已持久化为新版本, resumeId={}", resumeId);
            } catch (Exception e) {
                log.warn("持久化优化简历失败, resumeId={}: {}", resumeId, e.getMessage());
            }
        }
    }
}
