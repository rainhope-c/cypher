package com.example.Cypher.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

public class LLMClient {
    private final RestTemplate rest;
    private final String apiUrl;
    private final String apiKey;

    @Value("${ai.model.name}")
    private String modelName;

    public LLMClient(RestTemplate rest, String apiUrl, String apiKey) {
        this.rest = rest;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
    }

    public String chat(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model",modelName);
        body.put("messages", List.of(
                Map.of("role", "user", "content", prompt)
        ));

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
        ResponseEntity<Map> resp = rest.exchange(apiUrl, HttpMethod.POST, req, Map.class);

        List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.getBody().get("choices");
        return (String) ((Map) choices.get(0).get("message")).get("content");
    }
}
