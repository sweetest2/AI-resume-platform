package com.sweettest2.airesumeplatform.rag.embedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sweettest2.airesumeplatform.config.AiModelConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Embedding服务：调用兼容OpenAI格式的Embedding API，将文本转换为向量
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final AiModelConfig aiModelConfig;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    /**
     * 单条文本转向量
     */
    public List<Float> embed(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        List<List<Float>> batch = embedBatch(List.of(text));
        return batch.isEmpty() ? Collections.emptyList() : batch.get(0);
    }

    /**
     * 批量文本转向量（一次HTTP请求，节省网络开销）
     */
    public List<List<Float>> embedBatch(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return Collections.emptyList();
        }
        if (aiModelConfig.getApiKey() == null || aiModelConfig.getApiKey().isBlank()) {
            log.warn("AI_API_KEY 未配置，Embedding不可用，回退到关键词检索");
            return Collections.emptyList();
        }

        String url = aiModelConfig.getBaseUrl() + "/embeddings";

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", aiModelConfig.getEmbeddingModelName());

        // OpenAI格式：input可以是单个字符串或字符串数组
        ArrayNode inputNode = body.putArray("input");
        for (String text : texts) {
            inputNode.add(text);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiModelConfig.getApiKey());

        try {
            HttpEntity<String> entity = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
            log.debug("调用Embedding API, 文本数: {}, 模型: {}", texts.size(), aiModelConfig.getEmbeddingModelName());

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode data = root.get("data");
                if (data == null || !data.isArray()) {
                    log.error("Embedding响应格式异常: {}", response.getBody());
                    return Collections.emptyList();
                }

                List<List<Float>> result = new ArrayList<>();
                for (JsonNode item : data) {
                    JsonNode embeddingNode = item.get("embedding");
                    if (embeddingNode == null || !embeddingNode.isArray()) continue;
                    List<Float> vec = new ArrayList<>();
                    for (JsonNode val : embeddingNode) {
                        vec.add(val.floatValue());
                    }
                    result.add(vec);
                }
                log.debug("Embedding完成, 返回 {} 条向量, 维度: {}", result.size(),
                        result.isEmpty() ? 0 : result.get(0).size());
                return result;
            } else {
                log.error("Embedding API调用失败: {}", response.getBody());
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("Embedding API调用异常", e);
            return Collections.emptyList();
        }
    }
}
