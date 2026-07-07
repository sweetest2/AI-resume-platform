package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.orchestrator.AgentOrchestrator;
import com.sweettest2.airesumeplatform.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Agent编排（免登录）")
@RestController
@RequestMapping("/api/test/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentOrchestrator agentOrchestrator;

    @Operation(summary = "完整流程：JD分析→简历诊断→优化→面试题")
    @PostMapping("/full-pipeline")
    public Result<AgentContext> fullPipeline(@RequestBody PipelineRequest req) {
        AgentContext result = agentOrchestrator.runFullPipeline(req.getResumeText(), req.getJdText());
        return Result.success(result);
    }

    @Operation(summary = "Step1: JD分析")
    @PostMapping("/step/jd-analyze")
    public Result<String> stepJdAnalyze(@RequestBody StepRequest req) {
        return Result.success(agentOrchestrator.analyzeJdOnly(req.getJdText()));
    }

    @Operation(summary = "Step2: 简历诊断+优化")
    @PostMapping("/step/resume")
    public Result<StepResumeResult> stepResume(@RequestBody StepRequest req) {
        String diagnosis = agentOrchestrator.diagnoseResumeOnly(
                req.getResumeText(), req.getJdText(), req.getJdAnalysis());
        String optimized = agentOrchestrator.optimizeResumeOnly(req.getResumeText(), req.getJdText());
        StepResumeResult result = new StepResumeResult();
        result.setDiagnosis(diagnosis);
        result.setOptimized(optimized);
        return Result.success(result);
    }

    @Operation(summary = "Step3: 生成面试题")
    @PostMapping("/step/questions")
    public Result<AgentContext> stepQuestions(@RequestBody StepRequest req) {
        return Result.success(agentOrchestrator.generateQuestionsOnly(
                req.getResumeText(), req.getJdText()));
    }

    @Operation(summary = "单独评估面试回答")
    @PostMapping("/evaluate")
    public Result<String> evaluate(@RequestBody EvaluateRequest req) {
        String result = agentOrchestrator.evaluateAnswer(
                req.getQuestion(), req.getAnswer(), req.getExpectedPoints());
        return Result.success(result);
    }

    @Data
    public static class PipelineRequest {
        private String resumeText;
        private String jdText;
    }

    @Data
    public static class StepRequest {
        private String resumeText;
        private String jdText;
        private String jdAnalysis;
    }

    @Data
    public static class StepResumeResult {
        private String diagnosis;
        private String optimized;
    }

    @Data
    public static class EvaluateRequest {
        private String question;
        private String answer;
        private List<String> expectedPoints;
    }
}
