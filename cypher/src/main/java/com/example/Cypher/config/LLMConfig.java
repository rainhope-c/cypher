package com.example.Cypher.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Setter
@Getter
@Configuration
@ConfigurationProperties(prefix = "ai.model.api")
public class LLMConfig {
    private String url;
    private String key;

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public LLMClient llmClient(RestTemplate restTemplate){
        return new LLMClient(restTemplate,url,key);
    }
}
