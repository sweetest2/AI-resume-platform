package com.sweettest2.airesumeplatform.rag.retriever;

import com.sweettest2.airesumeplatform.rag.embedding.EmbeddingService;
import com.sweettest2.airesumeplatform.rag.store.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG检索器：召回相关文档
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RagRetriever {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    /**
     * 检索与query相关的文档
     */
    public String retrieve(String query, int topK) {
        log.debug("RAG检索: topK={}, query前50字={}", topK, query.substring(0, Math.min(50, query.length())));

        List<String> results;
        try {
            List<Float> queryEmbedding = embeddingService.embed(query);
            if (!queryEmbedding.isEmpty()) {
                results = vectorStoreService.search(queryEmbedding, topK);
            } else {
                results = vectorStoreService.keywordSearch(query, topK);
            }
        } catch (Exception e) {
            log.warn("RAG向量检索异常，降级为关键词检索: {}", e.getMessage());
            results = vectorStoreService.keywordSearch(query, topK);
        }

        if (results.isEmpty()) {
            return "";
        }
        return results.stream().collect(Collectors.joining("\n---\n"));
    }
}
