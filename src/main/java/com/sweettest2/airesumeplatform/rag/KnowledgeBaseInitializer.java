package com.sweettest2.airesumeplatform.rag;

import com.sweettest2.airesumeplatform.rag.embedding.EmbeddingService;
import com.sweettest2.airesumeplatform.rag.splitter.TextSplitter;
import com.sweettest2.airesumeplatform.rag.store.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 启动后异步加载 kb/ 目录下的知识库文件，切分→Embedding→入库
 * 加载失败不影响主业务流程，自动回退到关键词检索
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KnowledgeBaseInitializer {

    private final VectorStoreService vectorStoreService;
    private final EmbeddingService embeddingService;
    private final TextSplitter textSplitter;

    @Async
    @EventListener(ApplicationReadyEvent.class)
    public void init() {
        try {
            doInit();
        } catch (Exception e) {
            log.error("知识库加载失败，RAG将使用关键词检索降级: {}", e.getMessage());
        }
    }

    private void doInit() {
        log.info("========== 开始异步加载知识库 ==========");

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources;
        try {
            resources = resolver.getResources("classpath:kb/*.txt");
        } catch (Exception e) {
            log.warn("扫描kb目录失败: {}", e.getMessage());
            return;
        }

        if (resources.length == 0) {
            log.warn("kb/ 目录下没有知识库文件，跳过加载");
            return;
        }

        vectorStoreService.clear();

        int totalChunks = 0;
        for (Resource resource : resources) {
            try {
                String filename = resource.getFilename();
                String content = resource.getContentAsString(StandardCharsets.UTF_8);
                log.info("加载知识库: {}, {} 字符", filename, content.length());

                List<String> chunks = textSplitter.split(content, 500, 50);
                if (chunks.isEmpty()) continue;

                // 分批Embedding，每批最多10条，避免单次请求过大
                List<List<Float>> allEmbeddings = new java.util.ArrayList<>();
                for (int i = 0; i < chunks.size(); i += 10) {
                    int end = Math.min(i + 10, chunks.size());
                    List<String> batch = chunks.subList(i, end);
                    List<List<Float>> batchResult = embeddingService.embedBatch(batch);
                    if (!batchResult.isEmpty()) {
                        allEmbeddings.addAll(batchResult);
                    }
                }

                for (int i = 0; i < chunks.size(); i++) {
                    String id = filename + "_" + i;
                    List<Float> vec = i < allEmbeddings.size() ? allEmbeddings.get(i) : List.of();
                    vectorStoreService.store(id, chunks.get(i), vec,
                            Map.of("source", filename, "chunkIndex", i));
                }
                totalChunks += chunks.size();
                log.info("  -> {} 切分成 {} 片段，入库完成", filename, chunks.size());
            } catch (Exception e) {
                log.error("加载知识库文件失败: {}", resource.getFilename(), e);
            }
        }

        log.info("========== 知识库异步加载完成, 共 {} 片段 ==========", totalChunks);
    }
}
