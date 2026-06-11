package com.intern.finance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.deepseek")
public class DeepSeekProperties {

    private String apiKey;
    private String baseUrl = "https://api.deepseek.com/chat/completions";
    private String model = "deepseek-chat";
    private int connectTimeoutMs = 10000;
    private int readTimeoutMs = 60000;
}
