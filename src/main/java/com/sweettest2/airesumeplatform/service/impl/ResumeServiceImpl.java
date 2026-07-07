package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sweettest2.airesumeplatform.entity.JobDescription;
import com.sweettest2.airesumeplatform.entity.Resume;
import com.sweettest2.airesumeplatform.mapper.JobDescriptionMapper;
import com.sweettest2.airesumeplatform.mapper.ResumeMapper;
import com.sweettest2.airesumeplatform.prompt.PromptFactory;
import com.sweettest2.airesumeplatform.service.AiClientService;
import com.sweettest2.airesumeplatform.service.ResumeService;
import com.sweettest2.airesumeplatform.service.ResumeVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = {@Lazy})
public class ResumeServiceImpl extends ServiceImpl<ResumeMapper, Resume> implements ResumeService {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final JobDescriptionMapper jdMapper;
    private final ResumeVersionService resumeVersionService;

    @Override
    public Resume uploadResume(Long userId, String content, String title) {
        return uploadResume(userId, content, title, null);
    }

    @Override
    @Transactional
    public Resume uploadResume(Long userId, String content, String title, String fileUrl) {
        Resume resume = new Resume();
        resume.setUserId(userId);
        resume.setContent(content);
        resume.setTitle(title);
        resume.setFileUrl(fileUrl);
        resume.setVersion(1);
        save(resume);

        // 保存初始版本
        resumeVersionService.saveVersion(resume.getId(), content, null, "初始上传");
        log.info("简历上传成功: userId={}, resumeId={}, title={}", userId, resume.getId(), title);
        return resume;
    }

    @Override
    public Resume getResumeById(Long resumeId) {
        return getById(resumeId);
    }

    @Override
    public String aiOptimize(String resumeContent, String jdContent) {
        String prompt = promptFactory.buildResumeOptimizePrompt(resumeContent, jdContent);
        return aiClientService.chat("你是一位资深的简历优化顾问。", prompt);
    }

    @Override
    @Transactional
    public String optimizeById(Long resumeId, String jdContent) {
        Resume resume = getById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }

        // 优化前保存当前版本
        resumeVersionService.saveVersion(resumeId, resume.getContent(), resume.getStructuredData(), "AI优化前自动保存");

        // 执行AI优化
        String optimized = aiOptimize(resume.getContent(), jdContent);

        // 更新简历内容并保存优化后版本
        resume.setContent(optimized);
        updateById(resume);
        resumeVersionService.saveVersion(resumeId, optimized, null, "AI优化");

        return optimized;
    }

    @Override
    @Transactional
    public String optimizeResume(Long resumeId, Long jdId) {
        Resume resume = getById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }
        String jdContent = "";
        if (jdId != null) {
            JobDescription jd = jdMapper.selectById(jdId);
            if (jd != null) {
                jdContent = jd.getContent();
            }
        }

        // 优化前保存当前版本
        resumeVersionService.saveVersion(resumeId, resume.getContent(), resume.getStructuredData(), "AI优化前自动保存");

        // 执行AI优化
        String optimized = aiOptimize(resume.getContent(), jdContent);

        // 更新简历内容并保存优化后版本
        resume.setContent(optimized);
        updateById(resume);
        resumeVersionService.saveVersion(resumeId, optimized, null, "AI优化");

        return optimized;
    }

    @Override
    @Transactional
    public void saveOptimizedVersion(Long resumeId, String optimizedContent) {
        Resume resume = getById(resumeId);
        if (resume == null) {
            throw new RuntimeException("简历不存在");
        }

        // 保存优化后的内容为新版本
        resumeVersionService.saveVersion(resumeId, optimizedContent, null, "Agent Pipeline优化");
        log.info("Agent优化简历已保存为新版本: resumeId={}", resumeId);
    }
}
