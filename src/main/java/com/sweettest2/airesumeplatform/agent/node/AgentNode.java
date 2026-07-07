package com.sweettest2.airesumeplatform.agent.node;

import com.sweettest2.airesumeplatform.agent.context.AgentContext;

/**
 * Agent节点统一接口
 */
public interface AgentNode {

    /**
     * 执行Agent逻辑，结果写入context
     */
    void execute(AgentContext context);
}
