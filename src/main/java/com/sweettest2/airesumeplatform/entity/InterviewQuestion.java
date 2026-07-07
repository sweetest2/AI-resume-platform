package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("interview_question")
public class InterviewQuestion {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long sessionId;

    /** 题目序号 */
    private Integer questionOrder;

    /** 题目内容 */
    private String question;

    /** 题目类型: technical / behavioral */
    private String type;

    /** 难度: easy / medium / hard */
    private String difficulty;

    /** 期望得分点JSON */
    private String expectedPoints;

    /** 追问方向 */
    private String followUp;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
