package com.sweettest2.airesumeplatform.controller;

import com.sweettest2.airesumeplatform.common.result.Result;
import com.sweettest2.airesumeplatform.entity.Resume;
import com.sweettest2.airesumeplatform.entity.ResumeVersion;
import com.sweettest2.airesumeplatform.service.FileStorageService;
import com.sweettest2.airesumeplatform.service.ResumeParserService;
import com.sweettest2.airesumeplatform.service.ResumeService;
import com.sweettest2.airesumeplatform.service.ResumeVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@Tag(name = "简历管理")
@RestController
@RequestMapping("/api/resume")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;
    private final ResumeVersionService resumeVersionService;
    private final FileStorageService fileStorageService;
    private final ResumeParserService resumeParserService;

    @Operation(summary = "上传简历（文本）")
    @PostMapping("/upload")
    public Result<Resume> upload(@RequestAttribute Long userId,
                                 @RequestBody UploadRequest req) {
        return Result.success(resumeService.uploadResume(userId, req.getContent(), req.getTitle()));
    }

    @Operation(summary = "上传简历（文件）")
    @PostMapping("/upload-file")
    public Result<Resume> uploadFile(@RequestAttribute Long userId,
                                     @RequestParam("file") MultipartFile file) {
        // 验证文件类型
        String filename = file.getOriginalFilename();
        if (filename == null || !resumeParserService.isSupported(filename)) {
            return Result.fail("不支持的文件格式，仅支持 PDF/DOC/DOCX/TXT");
        }

        // 存储文件到磁盘
        String fileUrl = fileStorageService.store(userId, file);

        // 解析文件内容为文本
        String content = resumeParserService.parseToText(file);
        if (content == null || content.isBlank()) {
            return Result.fail("无法从文件中提取文本内容，请检查文件是否为空或格式是否正确");
        }

        // 使用原始文件名作为标题（去掉扩展名）
        String title = filename.replaceAll("\\.[^.]+$", "");

        return Result.success(resumeService.uploadResume(userId, content, title, fileUrl));
    }

    @Operation(summary = "获取简历详情")
    @GetMapping("/{id}")
    public Result<Resume> getResume(@PathVariable Long id) {
        return Result.success(resumeService.getResumeById(id));
    }

    @Operation(summary = "获取我的简历列表")
    @GetMapping("/my")
    public Result<List<Resume>> myResumes(@RequestAttribute Long userId) {
        return Result.success(resumeService.list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Resume>()
                        .eq(Resume::getUserId, userId)
                        .orderByDesc(Resume::getCreateTime)));
    }

    @Operation(summary = "AI优化简历（传入简历文本+JD）")
    @PostMapping("/ai-optimize")
    public Result<String> aiOptimize(@RequestBody OptimizeRequest req) {
        return Result.success(resumeService.aiOptimize(req.getResumeContent(), req.getJdContent()));
    }

    @Operation(summary = "AI优化简历（按简历ID+JD内容）")
    @PostMapping("/{id}/optimize")
    public Result<String> optimize(@PathVariable Long id, @RequestBody OptimizeRequest req) {
        return Result.success(resumeService.optimizeById(id, req.getJdContent()));
    }

    @Operation(summary = "删除简历")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute Long userId) {
        Resume resume = resumeService.getById(id);
        if (resume != null && resume.getUserId().equals(userId)) {
            // 删除关联的磁盘文件
            if (resume.getFileUrl() != null) {
                fileStorageService.delete(resume.getFileUrl());
            }
            resumeService.removeById(id);
        }
        return Result.success();
    }

    // ==================== 版本管理接口 ====================

    @Operation(summary = "获取简历版本列表")
    @GetMapping("/{id}/versions")
    public Result<List<ResumeVersion>> getVersions(@PathVariable Long id) {
        return Result.success(resumeVersionService.getVersions(id));
    }

    @Operation(summary = "获取指定版本详情")
    @GetMapping("/{id}/versions/{versionId}")
    public Result<ResumeVersion> getVersion(@PathVariable Long id, @PathVariable Long versionId) {
        ResumeVersion version = resumeVersionService.getVersion(versionId);
        if (!version.getResumeId().equals(id)) {
            return Result.fail("版本不属于该简历");
        }
        return Result.success(version);
    }

    @Operation(summary = "回滚到指定版本")
    @PostMapping("/{id}/versions/{versionId}/rollback")
    public Result<Resume> rollback(@PathVariable Long id, @PathVariable Long versionId) {
        return Result.success(resumeVersionService.rollback(id, versionId));
    }

    @Data
    public static class UploadRequest {
        private String title;
        private String content;
    }

    @Data
    public static class OptimizeRequest {
        private String resumeContent;
        private String jdContent;
    }
}
