package com.sweettest2.airesumeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sweettest2.airesumeplatform.entity.AnalysisReport;

import java.util.List;

public interface AnalysisService extends IService<AnalysisReport> {

    void triggerAnalysis(Long userId, Long resumeId, Long jdId);

    AnalysisReport getReport(Long reportId);

    /**
     * 获取用户的所有报告列表
     */
    List<AnalysisReport> getMyReports(Long userId);

    /**
     * 触发报告生成并返回报告ID
     */
    Long generateReport(Long userId, Long resumeId, Long jdId);
}
