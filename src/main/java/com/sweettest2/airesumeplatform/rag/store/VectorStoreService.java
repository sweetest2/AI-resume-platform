package com.sweettest2.airesumeplatform.rag.store;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 内存向量存储 —— 用余弦相似度做语义检索，同时支持关键词匹配回退
 */
@Slf4j
@Service
public class VectorStoreService {

    private final List<DocEntry> store = new CopyOnWriteArrayList<>();

    /**
     * 存一条文档片段
     */
    public void store(String id, String content, List<Float> embedding, Map<String, Object> metadata) {
        store.add(new DocEntry(id, content, embedding, metadata));
    }

    /**
     * 批量存储
     */
    public void storeBatch(List<DocEntry> entries) {
        store.addAll(entries);
    }

    /**
     * 向量检索：余弦相似度，返回TopK内容
     */
    public List<String> search(List<Float> queryEmbedding, int topK) {
        if (queryEmbedding == null || queryEmbedding.isEmpty() || store.isEmpty()) {
            return Collections.emptyList();
        }

        PriorityQueue<ScoredDoc> heap = new PriorityQueue<>(
                Comparator.comparingDouble(ScoredDoc::score));

        for (DocEntry entry : store) {
            if (entry.embedding() == null || entry.embedding().isEmpty()) continue;
            double score = cosineSimilarity(queryEmbedding, entry.embedding());
            heap.offer(new ScoredDoc(entry.content(), score));
            if (heap.size() > topK) {
                heap.poll(); // 保持堆大小，淘汰最低分
            }
        }

        // 从堆中取出，按分数倒序
        List<ScoredDoc> sorted = new ArrayList<>(heap);
        sorted.sort((a, b) -> Double.compare(b.score(), a.score()));

        List<String> results = new ArrayList<>();
        for (ScoredDoc doc : sorted) {
            results.add(doc.content());
        }
        log.debug("向量检索完成, topK={}, 命中: {}", topK, results.size());
        return results;
    }

    /**
     * 关键词检索（BM25简化版：TF匹配），向量检索的降级方案
     */
    public List<String> keywordSearch(String query, int topK) {
        if (query == null || query.isBlank() || store.isEmpty()) {
            return Collections.emptyList();
        }

        String[] keywords = query.toLowerCase().split("\\s+");

        PriorityQueue<ScoredDoc> heap = new PriorityQueue<>(
                Comparator.comparingDouble(ScoredDoc::score));

        for (DocEntry entry : store) {
            String content = entry.content().toLowerCase();
            double score = 0;
            for (String kw : keywords) {
                int count = countOccurrences(content, kw);
                if (count > 0) {
                    // 简单TF：命中次数越多分数越高
                    score += count;
                }
            }
            if (score > 0) {
                heap.offer(new ScoredDoc(entry.content(), score));
                if (heap.size() > topK) {
                    heap.poll();
                }
            }
        }

        List<ScoredDoc> sorted = new ArrayList<>(heap);
        sorted.sort((a, b) -> Double.compare(b.score(), a.score()));

        List<String> results = new ArrayList<>();
        for (ScoredDoc doc : sorted) {
            results.add(doc.content());
        }
        log.debug("关键词检索完成, topK={}, 命中: {}", topK, results.size());
        return results;
    }

    /**
     * 清空存储（重建索引时使用）
     */
    public void clear() {
        store.clear();
        log.info("向量存储已清空");
    }

    public int size() {
        return store.size();
    }

    /**
     * 余弦相似度：cos(θ) = (A·B) / (|A| * |B|)
     */
    private double cosineSimilarity(List<Float> a, List<Float> b) {
        if (a.size() != b.size()) return 0;
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.size(); i++) {
            dot += (double) a.get(i) * b.get(i);
            normA += (double) a.get(i) * a.get(i);
            normB += (double) b.get(i) * b.get(i);
        }
        if (normA == 0 || normB == 0) return 0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private int countOccurrences(String text, String keyword) {
        int count = 0, idx = 0;
        while ((idx = text.indexOf(keyword, idx)) != -1) {
            count++;
            idx += keyword.length();
        }
        return count;
    }

    // ---- 内部数据结构 ----

    public record DocEntry(String id, String content, List<Float> embedding, Map<String, Object> metadata) {}

    private record ScoredDoc(String content, double score) {}
}
