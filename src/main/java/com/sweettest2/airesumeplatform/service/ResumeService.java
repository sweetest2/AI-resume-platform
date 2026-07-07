package com.sweettest2.airesumeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sweettest2.airesumeplatform.entity.Resume;

public interface ResumeService extends IService<Resume> {

    Resume uploadResume(Long userId, String content, String title);

    Resume uploadResume(Long userId, String content, String title, String fileUrl);

    Resume getResumeById(Long resumeId);

    /**
     * AI优化简历（直接传文本）
     */
    String aiOptimize(String resumeContent, String jdContent);

    /**
     * AI优化简历（按简历ID）
     */
    String optimizeById(Long resumeId, String jdContent);

    String optimizeResume(Long resumeId, Long jdId);

    /**
     * 保存 AI 优化后的简历为新版本
     */
    void saveOptimizedVersion(Long resumeId, String optimizedContent);
}
