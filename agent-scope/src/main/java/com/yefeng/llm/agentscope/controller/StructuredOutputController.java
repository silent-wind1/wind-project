package com.yefeng.llm.agentscope.controller;

import com.alibaba.fastjson2.JSON;
import com.yefeng.llm.agentscope.config.AIProperties;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.message.TextBlock;
import io.agentscope.core.model.OpenAIChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/structured")
public class StructuredOutputController {
    @Resource
    private AIProperties aiProperties;

    @GetMapping("/chat")
    public String chat() {
        // 创建 Agent
        ReActAgent agent = ReActAgent.builder()
                .name("AnalysisAgent")
                .sysPrompt("You are an intelligent analysis assistant. " + "Analyze user requests and provide structured responses.")
                .model(OpenAIChatModel.builder()
                        .baseUrl(aiProperties.getBaseUrl())
                        .apiKey(aiProperties.getApiKey())
                        .modelName(aiProperties.getModelName())
                        .build())
                .build();
        // 提取联系人信息
        ContactInfo contactInfo = extractContactInfo(agent);
        System.out.println("Name: " + contactInfo.name);
        System.out.println("Email: " + contactInfo.email);
        System.out.println("Phone: " + contactInfo.phone);
        System.out.println("Company: " + contactInfo.company);
        return JSON.toJSONString(contactInfo);
    }

    private static ContactInfo extractContactInfo(ReActAgent agent) {
        Msg userMsg = Msg.builder().role(MsgRole.USER).content(
                TextBlock.builder()
                        .text("Extract contact info: Please contact Wind at wind@qq.com, phone +86 1797719651, company WindCompany.")
                        .build())
                .build();

        Msg result = agent.call(userMsg, ContactInfo.class).block();
        return result.getStructuredData(ContactInfo.class);
    }

    /**
     * 联系人信息
     */
    public static class ContactInfo {
        public String name;
        public String email;
        public String phone;
        public String company;
    }
}