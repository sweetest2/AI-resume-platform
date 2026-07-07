package com.sweettest2.airesumeplatform.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 简历文件解析服务接口
 */
public interface ResumeParserService {

    /**
     * 从上传文件中提取文本内容
     *
     * @param file 上传的文件（支持 PDF/DOC/DOCX/TXT）
     * @return 提取的文本内容
     */
    String parseToText(MultipartFile file);

    /**
     * 检查文件类型是否支持
     *
     * @param filename 文件名
     * @return 是否支持
     */
    boolean isSupported(String filename);
}
