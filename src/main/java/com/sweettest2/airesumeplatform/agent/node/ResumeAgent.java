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
 * 简历Agent：诊断简历问题 + 根据JD优化简历
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeAgent implements AgentNode {

    private final PromptFactory promptFactory;
    private final AiClientService aiClientService;
    private final RagRetriever ragRetriever;

    @Override
    public void execute(AgentContext context) {
        log.info("ResumeAgent: 开始诊断并优化简历");

        String ragContext = ragRetriever.retrieve(
                "简历优化 " + context.getJdText(), 3);

        String diagnosisPrompt = promptFactory.buildResumeDiagnosisPrompt(
                context.getResumeText(), context.getJdText(), context.getJdAnalysis());
        if (StringUtils.hasText(ragContext)) {
            diagnosisPrompt = diagnosisPrompt + "\n\n## 参考知识库（简历优化最佳实践）\n" + ragContext;
        }
        String diagnosis = aiClientService.chat("你是一位资深的简历优化顾问。", diagnosisPrompt);
        context.setResumeDiagnosis(diagnosis);

        String optimizePrompt = promptFactory.buildResumeOptimizePrompt(
                context.getResumeText(), context.getJdText());
        if (StringUtils.hasText(ragContext)) {
            optimizePrompt = optimizePrompt + "\n\n## 参考知识库（简历优化最佳实践）\n" + ragContext;
        }
        String optimized = aiClientService.chat("你是一位资深的简历优化顾问。", optimizePrompt);
        context.setOptimizedResume(optimized);

        log.info("ResumeAgent: 简历诊断+优化完成");
    }
}
