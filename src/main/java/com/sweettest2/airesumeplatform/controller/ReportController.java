package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.entity.AnalysisReport;
import com.sweettest2.airesumeplatform.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "面试报告")
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final AnalysisService analysisService;

    @Operation(summary = "获取分析报告")
    @GetMapping("/{id}")
    public Result<AnalysisReport> getReport(@PathVariable Long id) {
        return Result.success(analysisService.getReport(id));
    }

    @Operation(summary = "触发报告生成")
    @PostMapping("/generate")
    public Result<Long> generateReport(@RequestAttribute Long userId,
                                        @RequestParam Long resumeId,
                                        @RequestParam Long jdId) {
        return Result.success(analysisService.generateReport(userId, resumeId, jdId));
    }

    @Operation(summary = "获取我的报告列表")
    @GetMapping("/my-reports")
    public Result<java.util.List<AnalysisReport>> myReports(@RequestAttribute Long userId) {
        return Result.success(analysisService.getMyReports(userId));
    }
}
