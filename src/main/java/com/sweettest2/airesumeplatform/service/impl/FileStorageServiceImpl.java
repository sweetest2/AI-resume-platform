package com.sweettest2.airesumeplatform.service.impl;

import com.sweettest2.airesumeplatform.common.exception.BusinessException;
import com.sweettest2.airesumeplatform.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 本地文件存储服务实现
 */
@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    private final Path uploadDir;

    public FileStorageServiceImpl(@Value("${file.upload-dir:./uploads}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
            log.info("文件存储目录: {}", this.uploadDir);
        } catch (IOException e) {
            log.error("创建文件存储目录失败", e);
            throw new RuntimeException("无法创建文件存储目录", e);
        }
    }

    @Override
    public String store(Long userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        try {
            // 创建用户目录
            Path userDir = uploadDir.resolve(String.valueOf(userId));
            Files.createDirectories(userDir);

            // 生成唯一文件名：时间戳_原始文件名
            String originalFilename = file.getOriginalFilename();
            String filename = System.currentTimeMillis() + "_" + originalFilename;

            // 保存文件
            Path targetPath = userDir.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 返回相对路径：/uploads/{userId}/{filename}
            String fileUrl = "/uploads/" + userId + "/" + filename;
            log.info("文件存储成功: {}", fileUrl);
            return fileUrl;

        } catch (IOException e) {
            log.error("文件存储失败", e);
            throw new BusinessException("文件存储失败: " + e.getMessage());
        }
    }

    @Override
    public void delete(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            // 从URL路径解析文件路径：/uploads/{userId}/{filename}
            String relativePath = fileUrl.startsWith("/") ? fileUrl.substring(1) : fileUrl;
            Path filePath = uploadDir.resolve(relativePath).normalize();

            // 安全检查：确保文件在upload目录下
            if (!filePath.startsWith(uploadDir)) {
                log.warn("尝试删除非法路径的文件: {}", fileUrl);
                return;
            }

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileUrl);
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}", fileUrl, e);
        }
    }
}
