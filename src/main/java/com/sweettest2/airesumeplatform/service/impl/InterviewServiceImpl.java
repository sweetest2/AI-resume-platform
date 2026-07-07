package com.sweettest2.airesumeplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweettest2.airesumeplatform.agent.orchestrator.AgentOrchestrator;
import com.sweettest2.airesumeplatform.entity.*;
import com.sweettest2.airesumeplatform.mapper.*;
import com.sweettest2.airesumeplatform.service.InterviewService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl extends ServiceImpl<InterviewSessionMapper, InterviewSession> implements InterviewService {

    private final AgentOrchestrator agentOrchestrator;
    private final ResumeMapper resumeMapper;
    private final JobDescriptionMapper jdMapper;
    private final InterviewQuestionMapper questionMapper;
    private final InterviewAnswerMapper answerMapper;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public InterviewSession createSession(Long userId, Long resumeId, Long jdId, String roundType) {
        InterviewSession session = new InterviewSession();
        session.setUserId(userId);
        session.setResumeId(resumeId);
        session.setJdId(jdId);
        session.setRoundType(roundType);
        session.setStatus("ongoing");
        save(session);
        log.info("创建面试会话成功, sessionId={}", session.getId());
        return session;
    }

    @Override
    @Transactional
    public List<com.sweettest2.airesumeplatform.entity.InterviewQuestion> getQuestions(Long sessionId) {
        InterviewSession session = getById(sessionId);
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }

        // 检查是否已生成过题目
        List<com.sweettest2.airesumeplatform.entity.InterviewQuestion> existing = questionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<
                        com.sweettest2.airesumeplatform.entity.InterviewQuestion>()
                        .eq(com.sweettest2.airesumeplatform.entity.InterviewQuestion::getSessionId, sessionId)
                        .orderByAsc(com.sweettest2.airesumeplatform.entity.InterviewQuestion::getQuestionOrder));
        if (!existing.isEmpty()) {
            return existing;
        }

        // 获取简历和JD内容
        Resume resume = resumeMapper.selectById(session.getResumeId());
        JobDescription jd = jdMapper.selectById(session.getJdId());
        if (resume == null || jd == null) {
            throw new RuntimeException("简历或JD不存在");
        }

        try {
            // 通过Agent编排器生成面试题
            var ctx = agentOrchestrator.runFullPipeline(resume.getContent(), jd.getContent());
            var generated = ctx.getInterviewQuestions();

            // 持久化到数据库
            List<com.sweettest2.airesumeplatform.entity.InterviewQuestion> questions = new ArrayList<>();
            for (int i = 0; i < generated.size(); i++) {
                var gq = generated.get(i);
                com.sweettest2.airesumeplatform.entity.InterviewQuestion entity =
                        new com.sweettest2.airesumeplatform.entity.InterviewQuestion();
                entity.setSessionId(sessionId);
                entity.setQuestionOrder(i + 1);
                entity.setQuestion(gq.getQuestion());
                entity.setType(gq.getType());
                entity.setDifficulty(gq.getDifficulty());
                entity.setFollowUp(gq.getFollowUp());
                entity.setExpectedPoints(gq.getExpectedPoints() != null
                        ? objectMapper.writeValueAsString(gq.getExpectedPoints()) : null);
                questionMapper.insert(entity);
                questions.add(entity);
            }

            // 更新会话题目数量
            session.setQuestionCount(questions.size());
            updateById(session);

            log.info("面试题生成完成, sessionId={}, count={}", sessionId, questions.size());
            return questions;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("面试题序列化失败", e);
        }
    }

    @Override
    @Transactional
    public InterviewAnswer submitAnswer(Long questionId, String answer) {
        com.sweettest2.airesumeplatform.entity.InterviewQuestion question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new RuntimeException("面试题目不存在");
        }

        // 调用AI评分
        List<String> expectedPoints = null;
        if (question.getExpectedPoints() != null) {
            try {
                expectedPoints = objectMapper.readValue(
                        question.getExpectedPoints(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
            } catch (JsonProcessingException e) {
                log.warn("解析期望得分点失败", e);
            }
        }

        String evaluation = agentOrchestrator.evaluateAnswer(
                question.getQuestion(), answer, expectedPoints);

        // 解析评分
        int score = parseScore(evaluation);

        InterviewAnswer entity = new InterviewAnswer();
        entity.setQuestionId(questionId);
        entity.setSessionId(question.getSessionId());
        entity.setAnswer(answer);
        entity.setScore(score);
        entity.setScoreBreakdown(evaluation);
        answerMapper.insert(entity);

        log.info("回答提交并评分完成, questionId={}, score={}", questionId, score);
        return entity;
    }

    @Override
    @Transactional
    public InterviewSession completeSession(Long sessionId) {
        InterviewSession session = getById(sessionId);
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }
        if ("completed".equals(session.getStatus())) {
            return session;
        }

        // 计算总分
        List<InterviewAnswer> answers = answerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewAnswer>()
                        .eq(InterviewAnswer::getSessionId, sessionId));

        int totalScore = 0;
        for (InterviewAnswer answer : answers) {
            if (answer.getScore() != null) {
                totalScore += answer.getScore();
            }
        }

        session.setTotalScore(totalScore);
        session.setStatus("completed");
        updateById(session);

        log.info("面试会话完成, sessionId={}, totalScore={}", sessionId, totalScore);
        return session;
    }

    @Override
    public List<InterviewSession> getMySessions(Long userId) {
        return list(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewSession>()
                        .eq(InterviewSession::getUserId, userId)
                        .orderByDesc(InterviewSession::getCreateTime));
    }

    @Override
    public Map<String, Object> getSessionDetail(Long sessionId) {
        InterviewSession session = getById(sessionId);
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }

        List<InterviewQuestion> questions = questionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewQuestion>()
                        .eq(InterviewQuestion::getSessionId, sessionId)
                        .orderByAsc(InterviewQuestion::getQuestionOrder));

        List<InterviewAnswer> answers = answerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewAnswer>()
                        .eq(InterviewAnswer::getSessionId, sessionId));

        // 构建 questionId → answer 映射
        Map<Long, InterviewAnswer> answerMap = new java.util.HashMap<>();
        for (InterviewAnswer answer : answers) {
            answerMap.put(answer.getQuestionId(), answer);
        }

        // 合并题目和答案
        List<Map<String, Object>> qaList = new ArrayList<>();
        for (InterviewQuestion q : questions) {
            Map<String, Object> qa = new java.util.LinkedHashMap<>();
            qa.put("question", q);
            qa.put("answer", answerMap.get(q.getId()));
            qaList.add(qa);
        }

        Map<String, Object> detail = new java.util.LinkedHashMap<>();
        detail.put("session", session);
        detail.put("questions", qaList);
        return detail;
    }

    @Override
    public String getSessionReport(Long sessionId) {
        InterviewSession session = getById(sessionId);
        if (session == null) {
            throw new RuntimeException("面试会话不存在");
        }

        List<InterviewAnswer> answers = answerMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewAnswer>()
                        .eq(InterviewAnswer::getSessionId, sessionId));

        if (answers.isEmpty()) {
            return "暂无回答数据，请先完成面试题。";
        }

        // 获取题目内容
        List<InterviewQuestion> questions = questionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<InterviewQuestion>()
                        .eq(InterviewQuestion::getSessionId, sessionId)
                        .orderByAsc(InterviewQuestion::getQuestionOrder));

        Map<Long, InterviewQuestion> questionMap = new java.util.HashMap<>();
        for (InterviewQuestion q : questions) {
            questionMap.put(q.getId(), q);
        }

        // 构建总结 prompt
        StringBuilder sb = new StringBuilder();
        sb.append("## 面试回答记录\n\n");
        for (InterviewAnswer a : answers) {
            InterviewQuestion q = questionMap.get(a.getQuestionId());
            if (q != null) {
                sb.append("### 题目 ").append(q.getQuestionOrder()).append(": ").append(q.getQuestion()).append("\n");
                sb.append("- **用户回答**: ").append(a.getAnswer()).append("\n");
                sb.append("- **得分**: ").append(a.getScore() != null ? a.getScore() : "未评分").append("\n");
                if (a.getSuggestion() != null) {
                    sb.append("- **改进建议**: ").append(a.getSuggestion()).append("\n");
                }
                sb.append("\n");
            }
        }
        sb.append("## 总结\n");
        sb.append("总分: ").append(session.getTotalScore() != null ? session.getTotalScore() : 0);
        sb.append(", 题目数: ").append(questions.size());
        sb.append(", 已回答: ").append(answers.size());

        return sb.toString();
    }

    private int parseScore(String evaluation) {
        try {
            var root = objectMapper.readTree(evaluation);
            return root.path("score").asInt(0);
        } catch (Exception e) {
            return 0;
        }
    }
}
