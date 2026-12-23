package com.yefeng.llm.agentscope.demo;

import com.yefeng.llm.agentscope.config.DemoConfig;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.LongTermMemoryMode;
import io.agentscope.core.memory.bailian.BailianLongTermMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.model.OpenAIChatModel;

public class BailianAgentControlLongTermMemoryDemo {

    public static void main(String[] args) {
        DemoConfig config = DemoConfig.load();

        BailianLongTermMemory longTermMemory = BailianLongTermMemory.builder()
                .userId(config.userId())           // 关键：每个用户一个隔离的记忆空间
                .apiKey(config.apiKey())
                .memoryLibraryId(config.memoryLibraryId())
                .build();

        ReActAgent agent = ReActAgent.builder()
                .name("Assistant")
                .sysPrompt("""
                        You are a personal assistant. You have two memory tools:
                        - recordToMemory: save important user information for future
                        - retrieveFromMemory: recall info from past conversations
                        
                        Use them PROACTIVELY when:
                        - User mentions preferences, allergies, schedules, personal facts
                        - User asks about something that might require past context
                        """)
                .model(OpenAIChatModel.builder()
                        .baseUrl(config.baseUrl())
                        .apiKey(config.apiKey())
                        .modelName(config.modelName())
                        .stream(true)
                        .build())
                .memory(new InMemoryMemory())
                .longTermMemory(longTermMemory)
                .longTermMemoryMode(LongTermMemoryMode.AGENT_CONTROL)
                // 框架自动注册 recordToMemory + retrieveFromMemory 工具到 toolkit
                .build();

        // Agent 会自主决定调用 recordToMemory 工具
        Msg userMsg = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder().text("我是Wind，我喜欢看斗破苍穹").build())
                .build();
        Msg reply1 = agent.call(userMsg).block();
        // Agent 内部会触发：tool_call: recordToMemory(thinking="...", content=["User is Hollis", "User like 《斗破苍穹》"])


        // 后续对话 Agent 会自主调用 retrieveFromMemory 工具
        Msg userMsg2 = Msg.builder()
                .role(MsgRole.USER)
                .content(TextBlock.builder().text("给我推荐几本动漫吧").build())
                .build();

        BailianLongTermMemory longTermMemory2 = BailianLongTermMemory.builder()
                .userId(config.userId())
                .apiKey(config.apiKey())
                .memoryLibraryId(config.memoryLibraryId())
                .build();

        ReActAgent agent2 = ReActAgent.builder()
                .name("Assistant")
                .model(OpenAIChatModel.builder()
                        .baseUrl(config.baseUrl())
                        .apiKey(config.apiKey())
                        .modelName(config.modelName())
                        .build())
                .longTermMemory(longTermMemory2)
                .longTermMemoryMode(LongTermMemoryMode.AGENT_CONTROL)
                .build();
        Msg reply2 = agent.call(userMsg2).block();
        // Agent 内部会触发：tool_call: retrieveFromMemory(keywords=["小说"])

        System.out.println("Agent: " + reply2.getTextContent());
    }
}
