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

        // 调试用：打印 API Key，但不要打印完整 Key 以防泄露
        //System.out.println("LLMClient initialized with API Key (prefix): " + (apiKey != null && apiKey.length() > 5 ? apiKey.substring(0, 5) + "..." : apiKey));
        //System.out.println("LLMClient initialized with API URL: " + apiUrl);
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

        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String jsonBody = objectMapper.writeValueAsString(body);
            System.out.println("DeepSeek API Actual JSON Body: " + jsonBody);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            System.err.println("Error serializing body to JSON: " + e.getMessage());
        }

        System.out.println("DeepSeek API Request Body: " + body);

        HttpEntity<Map<String, Object>> req = new HttpEntity<>(body, headers);
        ResponseEntity<Map> resp = null;
        try {
            resp = rest.exchange(apiUrl, HttpMethod.POST, req, Map.class);

            List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.getBody().get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> firstChoice = (Map<String, Object>) choices.get(0);
                Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
                if (message != null) {
                    return (String) message.get("content");
                }
            }
            throw new RuntimeException("DeepSeek API 响应中未找到内容."); // 更清晰的错误信息
        } catch (org.springframework.web.client.HttpClientErrorException.BadRequest e) {
            // 捕获 400 Bad Request 错误，并打印详细的响应体，这通常包含 API 的具体错误信息
            System.err.println("从 DeepSeek API 收到 400 错误： " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
            throw new RuntimeException("调用 DeepSeek API 失败：400 Bad Request", e);
        } catch (Exception e) {
            System.err.println("调用 DeepSeek API 时发生错误: " + e.getMessage());
            e.printStackTrace(); // 打印完整的堆栈跟踪以获取更多详细信息
            throw new RuntimeException("调用 DeepSeek API 失败", e);
        }
    }
}
