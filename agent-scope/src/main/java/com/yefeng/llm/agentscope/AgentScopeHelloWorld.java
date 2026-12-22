package com.yefeng.llm.agentscope;

import com.yefeng.llm.agentscope.tools.SimpleTools;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.OpenAIChatModel;
import io.agentscope.core.tool.Toolkit;

/**
 * 本示例来自agent scope官网
 */
public class AgentScopeHelloWorld {

    public static void main(String[] args) {

        // 准备工具
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new SimpleTools());

        // 创建智能体
        ReActAgent jarvis = ReActAgent.builder()
                .name("Jarvis")
                .sysPrompt("你是一个名为 Wind 的助手")
                .model(OpenAIChatModel.builder()
                        .baseUrl("https://llm-llw2q8ksi4t4ique.cn-beijing.maas.aliyuncs.com/compatible-mode/v1")
                        .apiKey(System.getenv("APIKEY"))
                        .modelName("qwen4-max")
                        .build())
                .toolkit(toolkit)
                .build();

        // 发送消息
        Msg msg = Msg.builder()
                .textContent("你好！Wind，现在几点了？")
                .build();

        Msg response = jarvis.call(msg).block();
        System.out.println(response.getTextContent());
    }
}
