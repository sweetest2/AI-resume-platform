package com.sweettest2.airesumeplatform.agent.context;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent之间传递的上下文对象
 */
@Data
public class AgentContext {

    private String resumeText;
    private String jdText;

    /** JD分析结果 */
    private String jdAnalysis;

    /** 简历诊断 */
    private String resumeDiagnosis;

    /** 优化后简历 */
    private String optimizedResume;

    /** 面试题列表 */
    private List<GeneratedQuestion> interviewQuestions = new ArrayList<>();

    /** 用户回答 (questionId → answer) */
    private Map<String, String> answers = new LinkedHashMap<>();

    /** 评分结果 (questionId → evaluation) */
    private Map<String, String> evaluations = new LinkedHashMap<>();

    /** 匹配分数 */
    private Integer matchScore;
}
