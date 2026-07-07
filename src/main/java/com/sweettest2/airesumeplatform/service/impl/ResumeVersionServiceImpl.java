package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sweettest2.airesumeplatform.common.exception.BusinessException;
import com.sweettest2.airesumeplatform.entity.Resume;
import com.sweettest2.airesumeplatform.entity.ResumeVersion;
import com.sweettest2.airesumeplatform.mapper.ResumeMapper;
import com.sweettest2.airesumeplatform.mapper.ResumeVersionMapper;
import com.sweettest2.airesumeplatform.service.ResumeVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 简历版本管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeVersionServiceImpl implements ResumeVersionService {

    private final ResumeVersionMapper resumeVersionMapper;
    private final ResumeMapper resumeMapper;

    @Override
    @Transactional
    public ResumeVersion saveVersion(Long resumeId, String content, String structuredData, String changeLog) {
        // 获取当前最大版本号
        LambdaQueryWrapper<ResumeVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResumeVersion::getResumeId, resumeId)
                .orderByDesc(ResumeVersion::getVersion)
                .last("LIMIT 1");
        ResumeVersion latest = resumeVersionMapper.selectOne(wrapper);
        int nextVersion = (latest != null) ? latest.getVersion() + 1 : 1;

        // 创建新版本
        ResumeVersion version = new ResumeVersion();
        version.setResumeId(resumeId);
        version.setVersion(nextVersion);
        version.setContent(content);
        version.setStructuredData(structuredData);
        version.setChangeLog(changeLog);

        resumeVersionMapper.insert(version);
        log.info("简历版本保存成功: resumeId={}, version={}", resumeId, nextVersion);

        // 更新简历表的当前版本号
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume != null) {
            resume.setVersion(nextVersion);
            resume.setContent(content);
            resume.setStructuredData(structuredData);
            resumeMapper.updateById(resume);
        }

        return version;
    }

    @Override
    public List<ResumeVersion> getVersions(Long resumeId) {
        LambdaQueryWrapper<ResumeVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResumeVersion::getResumeId, resumeId)
                .orderByDesc(ResumeVersion::getVersion);
        return resumeVersionMapper.selectList(wrapper);
    }

    @Override
    public ResumeVersion getVersion(Long versionId) {
        ResumeVersion version = resumeVersionMapper.selectById(versionId);
        if (version == null) {
            throw new BusinessException("版本不存在");
        }
        return version;
    }

    @Override
    @Transactional
    public Resume rollback(Long resumeId, Long versionId) {
        // 获取目标版本
        ResumeVersion targetVersion = resumeVersionMapper.selectById(versionId);
        if (targetVersion == null || !targetVersion.getResumeId().equals(resumeId)) {
            throw new BusinessException("目标版本不存在或不属于该简历");
        }

        // 保存当前状态为新版本（记录回滚前的状态）
        Resume resume = resumeMapper.selectById(resumeId);
        if (resume == null) {
            throw new BusinessException("简历不存在");
        }
        saveVersion(resumeId, resume.getContent(), resume.getStructuredData(),
                "回滚前自动保存（从版本" + targetVersion.getVersion() + "回滚）");

        // 回滚到目标版本
        resume.setContent(targetVersion.getContent());
        resume.setStructuredData(targetVersion.getStructuredData());
        resumeMapper.updateById(resume);

        log.info("简历回滚成功: resumeId={}, 回滚到版本{}", resumeId, targetVersion.getVersion());
        return resume;
    }
}
