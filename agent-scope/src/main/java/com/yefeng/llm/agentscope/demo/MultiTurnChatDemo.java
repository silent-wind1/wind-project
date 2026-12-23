package com.yefeng.llm.agentscope.demo;

import com.yefeng.llm.agentscope.config.DemoConfig;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.model.OpenAIChatModel;

public class MultiTurnChatDemo {

    public static void main(String[] args) {
        DemoConfig config = DemoConfig.load();

        // 创建 Memory（负责维护会话历史）
        InMemoryMemory memory = new InMemoryMemory();

        // 创建 Agent
        ReActAgent agent = ReActAgent.builder()
                .name("MultiMemory")
                .sysPrompt("你是一个乐于助人的 AI 助手。请记住用户告诉你的内容。")
                .model(OpenAIChatModel.builder()
                        .baseUrl(config.baseUrl())
                        .apiKey(config.apiKey())
                        .modelName(config.modelName())
                        .build())
                .memory(memory) // 注入 Memory
                .build();

        // 第一轮测试
        Msg msg1 = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder()
                        .text("我的名字叫wind， 是一名软件工程师")
                        .build())
                .build();
        Msg replay1 = agent.call(msg1).block();
        System.out.println("Agent: " + replay1.getTextContent());

        Msg msg2 = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder()
                        .text("我的名字叫什么呢")
                        .build())
                .build();
        Msg replay2 = agent.call(msg2).block();
        System.out.println("Agent: " + replay2.getTextContent());


        Msg msg3 = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder()
                        .text("我是什么职业")
                        .build())
                .build();
        Msg replay3 = agent.call(msg3).block();
        System.out.println("Agent: " + replay3.getTextContent());

        // 查看 Memory 中的完整对话历史
        System.out.println("Total messages in memory: " + memory.getMessages().size());

    }
}
