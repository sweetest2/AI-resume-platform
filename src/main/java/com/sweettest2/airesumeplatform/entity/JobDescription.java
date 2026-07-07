package com.sweettest2.airesumeplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("job_description")
public class JobDescription {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String jobTitle;

    private String companyName;

    /** JD原始文本 */
    private String content;

    /** JD解析后的结构化JSON */
    private String parsedData;

    /** 关键词（逗号分隔） */
    private String keywords;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}
