package com.s8x.aiagent.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Getter
@Component
public class ApiKeyConfig {
    @Value("${spring.ai.dashscope.api-key}")
    private String apiDashScope;
}