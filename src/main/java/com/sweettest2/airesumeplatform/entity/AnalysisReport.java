package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("analysis_report")
public class AnalysisReport {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long resumeId;

    private Long jdId;

    /** 匹配分数（0-100） */
    private Integer matchScore;

    /** 简历优化建议JSON */
    private String optimizationSuggestions;

    /** JD分析结果JSON */
    private String jdAnalysis;

    /** 面试汇总JSON */
    private String interviewSummary;

    /** 综合报告内容 */
    private String reportContent;

    /** 状态: generating / completed */
    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
