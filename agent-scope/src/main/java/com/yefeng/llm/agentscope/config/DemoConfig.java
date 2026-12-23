package com.yefeng.llm.agentscope.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * demo.json 中的模型及长期记忆配置。
 */
public record DemoConfig(
        String apiKey,
        String baseUrl,
        String modelName,
        String userId,
        String memoryLibraryId) {

    private static final String RESOURCE = "demo.json";

    public static DemoConfig load() {
        try (InputStream input = DemoConfig.class.getClassLoader().getResourceAsStream(RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("找不到配置文件: " + RESOURCE);
            }
            JSONObject json = JSON.parseObject(new String(input.readAllBytes(), StandardCharsets.UTF_8));
            if (json == null) {
                throw new IllegalStateException("配置文件为空: " + RESOURCE);
            }
            return new DemoConfig(
                    requiredText(json, "apiKey"),
                    requiredText(json, "baseUrl"),
                    requiredText(json, "modelName"),
                    requiredText(json, "userId"),
                    requiredText(json, "memoryLibraryId"));
        } catch (IOException e) {
            throw new UncheckedIOException("读取配置文件失败: " + RESOURCE, e);
        }
    }

    private static String requiredText(JSONObject json, String key) {
        String value = json.getString(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("配置项缺失或为空: " + key);
        }
        return value;
    }
}
