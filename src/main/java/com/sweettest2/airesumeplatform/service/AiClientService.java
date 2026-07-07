package com.sweettest2.airesumeplatform.service;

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

import java.util.List;

/**
 * 大模型API调用服务（兼容OpenAI格式，支持通义千问等）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiClientService {

    private final AiModelConfig aiModelConfig;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    /**
     * 发送对话请求，返回AI回复文本
     */
    public String chat(String systemPrompt, String userMessage) {
        return chat(List.of(
                message("system", systemPrompt),
                message("user", userMessage)
        ));
    }

    /**
     * 发送多轮对话请求
     */
    public String chat(List<ObjectNode> messages) {
        if (aiModelConfig.getApiKey() == null || aiModelConfig.getApiKey().isBlank()) {
            throw new RuntimeException("AI_API_KEY 未配置，请设置环境变量 AI_API_KEY");
        }
        String url = aiModelConfig.getBaseUrl() + "/chat/completions";

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", aiModelConfig.getModelName());
        body.put("max_tokens", aiModelConfig.getMaxTokens());
        body.put("temperature", 0.7);

        ArrayNode messagesNode = body.putArray("messages");
        for (ObjectNode msg : messages) {
            messagesNode.add(msg);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiModelConfig.getApiKey());

        HttpEntity<String> entity;
        try {
            entity = new HttpEntity<>(objectMapper.writeValueAsString(body), headers);
        } catch (Exception e) {
            throw new RuntimeException("构建请求失败", e);
        }

        log.info("调用AI模型: {}, 消息数: {}", aiModelConfig.getModelName(), messages.size());

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                String content = root.path("choices").path(0).path("message").path("content").asText();
                log.info("AI回复成功, 长度: {}", content.length());
                return content;
            } else {
                log.error("AI调用失败: {}", response.getBody());
                throw new RuntimeException("AI调用失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            log.error("AI调用异常", e);
            throw new RuntimeException("AI服务调用异常: " + e.getMessage(), e);
        }
    }

    private ObjectNode message(String role, String content) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("role", role);
        node.put("content", content);
        return node;
    }
}
