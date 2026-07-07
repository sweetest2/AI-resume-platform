package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "岗位匹配")
@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchController {

    private final AnalysisService analysisService;

    @Operation(summary = "触发简历与岗位匹配分析")
    @PostMapping("/analyze")
    public Result<Void> analyze(@RequestAttribute Long userId,
                                @RequestParam Long resumeId,
                                @RequestParam Long jdId) {
        analysisService.triggerAnalysis(userId, resumeId, jdId);
        return Result.success();
    }
}
