package com.yefeng.llm.agentscope.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AIProperties {

    private String apiKey;

    private String modelName;

    private String baseUrl;
}
