package com.sweettest2.airesumeplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sweettest2.airesumeplatform.entity.InterviewAnswer;
import com.sweettest2.airesumeplatform.entity.InterviewQuestion;
import com.sweettest2.airesumeplatform.entity.InterviewSession;

import java.util.List;
import java.util.Map;

public interface InterviewService extends IService<InterviewSession> {

    InterviewSession createSession(Long userId, Long resumeId, Long jdId, String roundType);

    List<InterviewQuestion> getQuestions(Long sessionId);

    InterviewAnswer submitAnswer(Long questionId, String answer);

    /**
     * 完成面试会话，计算总分并更新状态
     */
    InterviewSession completeSession(Long sessionId);

    /**
     * 获取用户的所有面试会话列表
     */
    List<InterviewSession> getMySessions(Long userId);

    /**
     * 获取面试会话详情（包含题目和答案）
     */
    Map<String, Object> getSessionDetail(Long sessionId);

    /**
     * 生成面试总结报告
     */
    String getSessionReport(Long sessionId);
}
