package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweettest2.airesumeplatform.entity.JobDescription;
import com.sweettest2.airesumeplatform.mapper.JobDescriptionMapper;
import com.sweettest2.airesumeplatform.prompt.PromptFactory;
import com.sweettest2.airesumeplatform.service.AiClientService;
import com.sweettest2.airesumeplatform.service.JdService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JdServiceImpl extends ServiceImpl<JobDescriptionMapper, JobDescription> implements JdService {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final ObjectMapper objectMapper;

    @Override
    public JobDescription createJd(Long userId, String jobTitle, String companyName, String content) {
        JobDescription jd = new JobDescription();
        jd.setUserId(userId);
        jd.setJobTitle(jobTitle);
        jd.setCompanyName(companyName);
        jd.setContent(content);
        save(jd);
        return jd;
    }

    @Override
    public JobDescription getJdById(Long jdId) {
        return getById(jdId);
    }

    @Override
    public String parseJd(Long jdId) {
        JobDescription jd = getById(jdId);
        if (jd == null) {
            throw new RuntimeException("JD 不存在");
        }

        // 构建 prompt 并调用 AI
        String prompt = promptFactory.buildJdAnalyzePrompt(jd.getContent());
        String aiResponse = aiClientService.chat("你是一位专业的岗位分析师。", prompt);

        // 尝试解析 AI 返回的 JSON，提取 keywords
        try {
            // 从 AI 回复中提取 JSON（可能包裹在 markdown code block 中）
            String jsonStr = extractJson(aiResponse);
            JsonNode root = objectMapper.readTree(jsonStr);

            // 提取关键词
            List<String> keywords = new ArrayList<>();
            if (root.has("keywords") && root.get("keywords").isArray()) {
                for (JsonNode kw : root.get("keywords")) {
                    keywords.add(kw.asText());
                }
            }
            // 也加入核心技能作为关键词
            if (root.has("core_skills") && root.get("core_skills").isArray()) {
                for (JsonNode skill : root.get("core_skills")) {
                    String s = skill.asText();
                    if (!keywords.contains(s)) {
                        keywords.add(s);
                    }
                }
            }

            // 保存解析结果到数据库
            jd.setParsedData(jsonStr);
            jd.setKeywords(String.join(",", keywords));
            updateById(jd);

            log.info("JD 解析成功: jdId={}, keywords={}", jdId, keywords);
        } catch (Exception e) {
            // 即使 JSON 解析失败，也把 AI 原文保存
            log.warn("JD 解析结果 JSON 解析失败，保存原文: {}", e.getMessage());
            jd.setParsedData(aiResponse);
            updateById(jd);
        }

        return aiResponse;
    }

    /**
     * 从 AI 回复中提取 JSON 字符串（去除 markdown code block 包裹）
     */
    private String extractJson(String text) {
        if (text == null) return "{}";
        String trimmed = text.trim();
        // 去除 ```json ... ``` 包裹
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            int lastBacktick = trimmed.lastIndexOf("```");
            if (firstNewline > 0 && lastBacktick > firstNewline) {
                trimmed = trimmed.substring(firstNewline + 1, lastBacktick).trim();
            }
        }
        return trimmed;
    }
}
