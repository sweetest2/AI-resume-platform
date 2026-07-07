package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("resume_version")
public class ResumeVersion {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long resumeId;

    private Integer version;

    private String content;

    private String structuredData;

    /** 变更说明 */
    private String changeLog;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
