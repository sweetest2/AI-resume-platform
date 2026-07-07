package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_session")
public class InterviewSession {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private Long resumeId;

    private Long jdId;

    /** 面试轮次: technical / behavioral / comprehensive */
    private String roundType;

    /** 状态: ongoing / completed */
    private String status;

    /** 总分 */
    private Integer totalScore;

    /** 题目数量 */
    private Integer questionCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
