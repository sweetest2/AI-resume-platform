package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.entity.InterviewAnswer;
import com.sweettest2.airesumeplatform.entity.InterviewQuestion;
import com.sweettest2.airesumeplatform.entity.InterviewSession;
import com.sweettest2.airesumeplatform.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "模拟面试")
@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @Operation(summary = "创建面试会话")
    @PostMapping("/session")
    public Result<InterviewSession> createSession(@RequestAttribute Long userId,
                                                   @RequestParam Long resumeId,
                                                   @RequestParam Long jdId,
                                                   @RequestParam(defaultValue = "comprehensive") String roundType) {
        return Result.success(interviewService.createSession(userId, resumeId, jdId, roundType));
    }

    @Operation(summary = "获取面试题列表")
    @GetMapping("/session/{sessionId}/questions")
    public Result<List<InterviewQuestion>> getQuestions(@PathVariable Long sessionId) {
        return Result.success(interviewService.getQuestions(sessionId));
    }

    @Operation(summary = "提交回答并获取AI评分")
    @PostMapping("/answer")
    public Result<InterviewAnswer> submitAnswer(@RequestParam Long questionId,
                                                 @RequestBody String answer) {
        return Result.success(interviewService.submitAnswer(questionId, answer));
    }

    @Operation(summary = "完成面试会话")
    @PostMapping("/session/{sessionId}/complete")
    public Result<InterviewSession> completeSession(@PathVariable Long sessionId) {
        return Result.success(interviewService.completeSession(sessionId));
    }

    @Operation(summary = "获取我的面试列表")
    @GetMapping("/my-sessions")
    public Result<List<InterviewSession>> mySessions(@RequestAttribute Long userId) {
        return Result.success(interviewService.getMySessions(userId));
    }

    @Operation(summary = "获取面试详情（含题目和答案）")
    @GetMapping("/session/{sessionId}")
    public Result<java.util.Map<String, Object>> getSessionDetail(@PathVariable Long sessionId) {
        return Result.success(interviewService.getSessionDetail(sessionId));
    }

    @Operation(summary = "获取面试总结报告")
    @GetMapping("/session/{sessionId}/report")
    public Result<String> getSessionReport(@PathVariable Long sessionId) {
        return Result.success(interviewService.getSessionReport(sessionId));
    }
}
