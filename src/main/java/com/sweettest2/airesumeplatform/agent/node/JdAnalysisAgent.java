package com.sweettest2.airesumeplatform.agent.node;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;
import com.sweettest2.airesumeplatform.prompt.PromptFactory;
import com.sweettest2.airesumeplatform.rag.retriever.RagRetriever;
import com.sweettest2.airesumeplatform.service.AiClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 岗位JD分析Agent：提取关键技能、要求
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JdAnalysisAgent implements AgentNode {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final RagRetriever ragRetriever;

    @Override
    public void execute(AgentContext context) {
        log.info("JdAnalysisAgent: 开始分析JD");

        String prompt = promptFactory.buildJdAnalyzePrompt(context.getJdText());
        String ragContext = ragRetriever.retrieve(context.getJdText(), 3);
        if (StringUtils.hasText(ragContext)) {
            prompt = prompt + "\n\n## 参考知识库（同类岗位标准要求）\n" + ragContext;
        }

        String result = aiClientService.chat("你是一位专业的岗位分析师。", prompt);
        context.setJdAnalysis(result);
        log.info("JdAnalysisAgent: JD分析完成");
    }
}
