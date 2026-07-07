package com.sweettest2.airesumeplatform.rag.loader;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * 加载JD、面试题等文档
 */
@Slf4j
@Component
public class DocumentLoader {

    /**
     * 从文件加载文档内容
     */
    public String loadFromFile(Path filePath) throws IOException {
        log.info("加载文档: {}", filePath);
        return Files.readString(filePath);
    }

    /**
     * 将文本按段落拆分为文档片段
     */
    public List<String> loadAsChunks(String content) {
        return List.of(content.split("\n\n+"));
    }
}
