package com.yefeng.llm.agentscope.controller;

import com.yefeng.llm.agentscope.config.AIProperties;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.ExecutionConfig;
import io.agentscope.core.model.OpenAIChatModel;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Objects;

@RestController
@RequestMapping("/retry")
public class RetryController {

    @Resource
    private AIProperties aiProperties;

    @GetMapping("/chat")
    public String chat() {
        //  给模型调用设置更短的超时和更多重试
        ExecutionConfig modelConfig = ExecutionConfig.builder()
                .timeout(Duration.ofSeconds(30))        // 单次请求超时30秒
                .maxAttempts(5)                         // 最多尝试5次（1次初始 + 4次重试）
                .initialBackoff(Duration.ofSeconds(1))  // 首次重试等1秒
                .maxBackoff(Duration.ofSeconds(15))     // 退避上限15秒
                .backoffMultiplier(2.0)                 // 指数退避：1s -> 2s -> 4s -> 8s -> 15s
                .retryOn(ExecutionConfig.RETRYABLE_ERRORS)  // 使用默认可重试条件
                .build();

        // 给工具调用设置更长的超时（某些工具耗时较长）
        ExecutionConfig toolConfig = ExecutionConfig.builder()
                .timeout(Duration.ofMinutes(10))        // 工具执行最多等10分钟
                .maxAttempts(2)                         // 最多重试1次
                .initialBackoff(Duration.ofSeconds(3))
                .retryOn(error -> error instanceof java.io.IOException) // 仅网络错误时重试
                .build();

        // === 构建 Agent，分别指定模型和工具的执行配置 ===
        ReActAgent agent = ReActAgent.builder()
                .name("RobustAgent")
                .sysPrompt("You are a reliable assistant.")
                .model(OpenAIChatModel.builder()
                        .baseUrl(aiProperties.getBaseUrl())
                        .apiKey(aiProperties.getApiKey())
                        .modelName(aiProperties.getModelName())
                        .stream(true)
                        .build())
                .modelExecutionConfig(modelConfig)   // 模型调用的超时重试
                .toolExecutionConfig(toolConfig)     // 工具调用的超时重试
                .build();

        Msg msg = Msg.builder()
                .textContent("你是谁，现在几点了？")
                .build();

        return Objects.requireNonNull(agent.call(msg).block()).getTextContent();
    }
}