package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_answer")
public class InterviewAnswer {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long questionId;

    private Long sessionId;

    /** 用户回答内容 */
    private String answer;

    /** AI评分（0-100） */
    private Integer score;

    /** 评分明细JSON */
    private String scoreBreakdown;

    /** 优点 */
    private String strengths;

    /** 不足 */
    private String weaknesses;

    /** 改进建议 */
    private String suggestion;

    /** 参考答案 */
    private String modelAnswer;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
