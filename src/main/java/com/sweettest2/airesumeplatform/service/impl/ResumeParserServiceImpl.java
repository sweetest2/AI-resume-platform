package com.sweettest2.airesumeplatform.service.impl;

import com.sweettest2.airesumeplatform.common.exception.BusinessException;
import com.sweettest2.airesumeplatform.service.ResumeParserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * 简历文件解析服务实现
 * 支持 PDF / DOC / DOCX / TXT 格式
 */
@Slf4j
@Service
public class ResumeParserServiceImpl implements ResumeParserService {

    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "doc", "docx", "txt");

    @Override
    public String parseToText(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isEmpty()) {
            throw new BusinessException("文件名不能为空");
        }

        String extension = getExtension(filename).toLowerCase();

        try {
            return switch (extension) {
                case "pdf" -> parsePdf(file);
                case "doc" -> parseDoc(file);
                case "docx" -> parseDocx(file);
                case "txt" -> parseTxt(file);
                default -> throw new BusinessException("不支持的文件格式: " + extension);
            };
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件解析失败: {}", filename, e);
            throw new BusinessException("文件解析失败: " + e.getMessage());
        }
    }

    @Override
    public boolean isSupported(String filename) {
        if (filename == null || filename.isEmpty()) {
            return false;
        }
        String extension = getExtension(filename).toLowerCase();
        return SUPPORTED_EXTENSIONS.contains(extension);
    }

    /**
     * 解析 PDF 文件
     */
    private String parsePdf(MultipartFile file) throws Exception {
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("PDF解析完成, 文本长度: {}", text.length());
            return text.trim();
        }
    }

    /**
     * 解析 DOC 文件（旧版 Word 格式）
     */
    private String parseDoc(MultipartFile file) throws Exception {
        try (InputStream is = file.getInputStream();
             HWPFDocument document = new HWPFDocument(is);
             WordExtractor extractor = new WordExtractor(document)) {
            String text = extractor.getText();
            log.info("DOC解析完成, 文本长度: {}", text.length());
            return text.trim();
        }
    }

    /**
     * 解析 DOCX 文件（新版 Word 格式）
     */
    private String parseDocx(MultipartFile file) throws Exception {
        try (InputStream is = file.getInputStream();
             XWPFDocument document = new XWPFDocument(is);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            String text = extractor.getText();
            log.info("DOCX解析完成, 文本长度: {}", text.length());
            return text.trim();
        }
    }

    /**
     * 解析 TXT 文件
     */
    private String parseTxt(MultipartFile file) throws Exception {
        String text = new String(file.getBytes(), StandardCharsets.UTF_8);
        log.info("TXT解析完成, 文本长度: {}", text.length());
        return text.trim();
    }

    /**
     * 获取文件扩展名
     */
    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return "";
        }
        return filename.substring(dotIndex + 1);
    }
}
