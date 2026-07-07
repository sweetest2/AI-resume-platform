package com.sweettest2.airesumeplatform.service;

import com.sweettest2.airesumeplatform.entity.ResumeVersion;

import java.util.List;

/**
 * 简历版本管理服务接口
 */
public interface ResumeVersionService {

    /**
     * 保存新版本（自动递增版本号）
     *
     * @param resumeId       简历ID
     * @param content        版本内容
     * @param structuredData 结构化数据
     * @param changeLog      变更说明
     * @return 保存的版本记录
     */
    ResumeVersion saveVersion(Long resumeId, String content, String structuredData, String changeLog);

    /**
     * 获取某简历的所有版本列表（按版本号降序）
     *
     * @param resumeId 简历ID
     * @return 版本列表
     */
    List<ResumeVersion> getVersions(Long resumeId);

    /**
     * 获取指定版本详情
     *
     * @param versionId 版本ID
     * @return 版本记录
     */
    ResumeVersion getVersion(Long versionId);

    /**
     * 回滚到指定版本
     *
     * @param resumeId  简历ID
     * @param versionId 目标版本ID
     * @return 更新后的简历
     */
    com.sweettest2.airesumeplatform.entity.Resume rollback(Long resumeId, Long versionId);
}
