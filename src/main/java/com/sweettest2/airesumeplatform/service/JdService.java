package com.sweettest2.airesumeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sweettest2.airesumeplatform.entity.JobDescription;

public interface JdService extends IService<JobDescription> {

    JobDescription createJd(Long userId, String jobTitle, String companyName, String content);

    JobDescription getJdById(Long jdId);

    /**
     * AI 解析 JD，提取结构化信息（技能、经验、学历等）
     * 结果存入 parsedData 和 keywords 字段
     *
     * @param jdId JD ID
     * @return 解析后的结构化分析文本（Markdown）
     */
    String parseJd(Long jdId);
}
