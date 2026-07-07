package com.sweettest2.airesumeplatform.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {

    /**
     * 存储上传文件到本地磁盘
     *
     * @param userId 用户ID
     * @param file   上传的文件
     * @return 文件访问URL（相对路径）
     */
    String store(Long userId, MultipartFile file);

    /**
     * 删除文件
     *
     * @param fileUrl 文件URL
     */
    void delete(String fileUrl);
}
