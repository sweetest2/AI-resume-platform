package com.sweettest2.airesumeplatform.agent.node;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.context.GeneratedQuestion;
import com.sweettest2.airesumeplatform.prompt.PromptFactory;
import com.sweettest2.airesumeplatform.rag.retriever.RagRetriever;
import com.sweettest2.airesumeplatform.service.AiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 评分Agent：对面试回答评分并给建议
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationAgent implements AgentNode {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final RagRetriever ragRetriever;

    @Override
    public void execute(AgentContext context) {
        log.info("EvaluationAgent: 开始评估回答");

        for (GeneratedQuestion q : context.getInterviewQuestions()) {
            String answer = context.getAnswers().get(q.getQuestionId());
            if (answer == null || answer.isEmpty()) {
                continue;
            }
            String expectedPoints = q.getExpectedPoints() != null
                    ? String.join("\n", q.getExpectedPoints())
                    : "";
            String prompt = promptFactory.buildAnswerEvaluatePrompt(q.getQuestion(), answer, expectedPoints);
            String ragContext = ragRetriever.retrieve(q.getQuestion(), 2);
            if (StringUtils.hasText(ragContext)) {
                prompt = prompt + "\n\n## 参考知识库（相关面试题参考答案要点）\n" + ragContext;
            }
            String evaluation = aiClientService.chat("你是一位专业的面试评估专家。", prompt);
            context.getEvaluations().put(q.getQuestionId(), evaluation);
        }

        log.info("EvaluationAgent: 评估完成, 数量: {}", context.getEvaluations().size());
    }

    public String evaluateSingle(String question, String answer, List<String> expectedPoints) {
        String points = expectedPoints != null ? String.join("\n", expectedPoints) : "";
        String prompt = promptFactory.buildAnswerEvaluatePrompt(question, answer, points);
        String ragContext = ragRetriever.retrieve(question, 2);
        if (StringUtils.hasText(ragContext)) {
            prompt = prompt + "\n\n## 参考知识库（相关面试题参考答案要点）\n" + ragContext;
        }
        return aiClientService.chat("你是一位专业的面试评估专家。", prompt);
    }
}
