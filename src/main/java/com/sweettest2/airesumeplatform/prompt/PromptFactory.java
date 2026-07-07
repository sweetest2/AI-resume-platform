package com.sweettest2.airesumeplatform.prompt;

import com.sweettest2.airesumeplatform.common.constants.PromptConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 按场景创建Prompt
 */
@Slf4j
@Component
public class PromptFactory {

    private final Map<String, String> templateCache = new ConcurrentHashMap<>();

    /**
     * 构建简历诊断Prompt
     */
    public String buildResumeDiagnosisPrompt(String resumeContent, String jdContent, String jdAnalysis) {
        return loadTemplate(PromptConstant.RESUME_DIAGNOSIS)
                .replace("{resume_content}", resumeContent)
                .replace("{jd_content}", jdContent)
                .replace("{jd_analysis}", jdAnalysis != null ? jdAnalysis : "");
    }

    /**
     * 构建简历优化Prompt
     */
    public String buildResumeOptimizePrompt(String resumeContent, String jdContent) {
        return loadTemplate(PromptConstant.RESUME_OPTIMIZE)
                .replace("{resume_content}", resumeContent)
                .replace("{jd_content}", jdContent);
    }

    /**
     * 构建JD分析Prompt
     */
    public String buildJdAnalyzePrompt(String jdContent) {
        return loadTemplate(PromptConstant.JD_ANALYZE)
                .replace("{jd_content}", jdContent);
    }

    /**
     * 构建面试题生成Prompt
     */
    public String buildInterviewQuestionPrompt(String resumeContent, String jdContent,
                                                String roundType, List<String> askedQuestions, int count) {
        String asked = askedQuestions != null ? String.join("\n", askedQuestions) : "无";
        return loadTemplate(PromptConstant.INTERVIEW_QUESTION)
                .replace("{resume_content}", resumeContent)
                .replace("{jd_content}", jdContent)
                .replace("{round_type}", roundType)
                .replace("{asked_questions}", asked)
                .replace("{question_count}", String.valueOf(count));
    }

    /**
     * 构建回答评估Prompt
     */
    public String buildAnswerEvaluatePrompt(String question, String answer, String expectedPoints) {
        return loadTemplate(PromptConstant.ANSWER_EVALUATE)
                .replace("{question}", question)
                .replace("{answer}", answer)
                .replace("{expected_points}", expectedPoints);
    }

    private String loadTemplate(String path) {
        return templateCache.computeIfAbsent(path, p -> {
            try {
                ClassPathResource resource = new ClassPathResource(p);
                return resource.getContentAsString(StandardCharsets.UTF_8);
            } catch (IOException e) {
                log.error("加载Prompt模板失败: {}", p, e);
                return "";
            }
        });
    }
}
