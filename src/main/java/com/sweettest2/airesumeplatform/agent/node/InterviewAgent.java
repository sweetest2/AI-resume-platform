package com.sweettest2.airesumeplatform.agent.node;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.agent.context.GeneratedQuestion;
import com.sweettest2.airesumeplatform.prompt.PromptFactory;
import com.sweettest2.airesumeplatform.rag.retriever.RagRetriever;
import com.sweettest2.airesumeplatform.service.AiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 模拟面试Agent：根据JD+简历生成面试题
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewAgent implements AgentNode {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final RagRetriever ragRetriever;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void execute(AgentContext context) {
        log.info("InterviewAgent: 开始生成面试题");

        String prompt = promptFactory.buildInterviewQuestionPrompt(
                context.getResumeText(), context.getJdText(),
                "comprehensive", null, 5);
        String ragContext = ragRetriever.retrieve(
                "面试题目 " + context.getJdText(), 3);
        if (StringUtils.hasText(ragContext)) {
            prompt = prompt + "\n\n## 参考知识库（同类岗位高频面试题）\n" + ragContext;
        }

        String result = aiClientService.chat("你是一位资深的技术面试官。", prompt);

        List<GeneratedQuestion> questions = parseQuestions(result);
        context.setInterviewQuestions(questions);

        log.info("InterviewAgent: 面试题生成完成, 数量: {}", questions.size());
    }

    private List<GeneratedQuestion> parseQuestions(String result) {
        String json = extractJson(result);
        if (json != null) {
            try {
                JsonNode root = objectMapper.readTree(json);
                JsonNode questionsNode = root.get("questions");
                if (questionsNode != null && questionsNode.isArray()) {
                    List<GeneratedQuestion> list = new ArrayList<>();
                    for (JsonNode node : questionsNode) {
                        GeneratedQuestion q = new GeneratedQuestion();
                        q.setQuestionId(getText(node, "question_id"));
                        q.setQuestion(getText(node, "question"));
                        q.setType(getText(node, "type"));
                        q.setDifficulty(getText(node, "difficulty"));
                        q.setFollowUp(getText(node, "follow_up"));
                        List<String> points = new ArrayList<>();
                        JsonNode ep = node.get("expected_points");
                        if (ep != null && ep.isArray()) {
                            for (JsonNode p : ep) points.add(p.asText());
                        }
                        q.setExpectedPoints(points);
                        list.add(q);
                    }
                    return list;
                }
            } catch (Exception e) {
                log.warn("JSON解析失败，回退到文本分割", e);
            }
        }
        return fallbackParse(result);
    }

    private String extractJson(String text) {
        Matcher m = Pattern.compile("```json\\s*\\n?([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) return m.group(1).trim();
        m = Pattern.compile("\\{[\\s\\S]*\"questions\"[\\s\\S]*\\}").matcher(text);
        if (m.find()) return m.group();
        return null;
    }

    private String getText(JsonNode node, String field) {
        JsonNode n = node.get(field);
        return n != null ? n.asText() : null;
    }

    private List<GeneratedQuestion> fallbackParse(String result) {
        String[] lines = result.split("(?=\\d+[.、])");
        List<GeneratedQuestion> list = new ArrayList<>();
        int id = 1;
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.length() > 5) {
                GeneratedQuestion q = new GeneratedQuestion();
                q.setQuestionId("q" + id++);
                q.setQuestion(trimmed);
                q.setType("technical");
                q.setDifficulty("medium");
                q.setExpectedPoints(List.of());
                list.add(q);
            }
        }
        return list;
    }
}
