package com.example.Cypher.service; // 假设你的服务包是 service

import com.example.Cypher.model.AIAnalysisResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus; // 导入 HttpStatus
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException; // 导入这个

import reactor.core.publisher.Mono;
// AIAnalysisResult 是你自定义的类，假设它有 setSummary 方法
// public class AIAnalysisResult { private String summary; public void setSummary(String summary) { this.summary = summary; } @Override public String toString() { return "AIAnalysisResult [summary=" + summary + "]"; } }

@Service
public class AIAnalysisService {
    @Value("${ai.model.api.url}")
    private String aiApiUrl;
    @Value("${ai.model.api.key}")
    private String aiApiKey;
    @Value("${ai.model.name:deepseek-chat}")
    private String aiModelName;

    private WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        // 调试打印：确认 WebClient 初始化时使用的 Key 和 URL
        System.out.println("AIAnalysisService initialized. Base URL: " + aiApiUrl);
        System.out.println("AIAnalysisService initialized. API Key prefix: " + (aiApiKey != null && aiApiKey.length() > 5 ? aiApiKey.substring(0, 5) + "..." : aiApiKey));
        System.out.println("AIAnalysisService initialized. Model Name: " + aiModelName); // 打印模型名称

        this.webClient = WebClient.builder()
                .baseUrl(aiApiUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiApiKey)
                .build();
    }

    public Mono<AIAnalysisResult> anlyzeText(String text) {
        System.out.println("AIAnalysisService.anlyzeText() called with text: " + text); // 确认方法被调用

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiModelName);
        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode userMessage = objectMapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", text);
        messages.add(userMessage);

        requestBody.set("messages", messages);

        // 调试打印：WebClient 实际发送的 JSON 请求体
        String jsonRequestBody = requestBody.toString();
        System.out.println("WebClient Request JSON Body: " + jsonRequestBody);

        return webClient.post()
                .bodyValue(jsonRequestBody) // 直接使用 toString() 的结果
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::parseAIResponse)
                .onErrorResume(WebClientResponseException.class, e -> { // 捕获 WebClientResponseException
                    System.err.println("AI模型分析失败: HTTP Status " + e.getStatusCode() + ", Error Message: " + e.getMessage());
                    // 打印 DeepSeek API 返回的原始错误响应体
                    System.err.println("DeepSeek API Raw Error Response Body: " + e.getResponseBodyAsString());

                    if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED) || e.getStatusCode().equals(HttpStatus.FORBIDDEN)) {
                        System.err.println("认证或权限错误！请检查 API Key 是否正确、过期、被禁用或余额不足。");
                    } else if (e.getStatusCode().equals(HttpStatus.BAD_REQUEST)) {
                        System.err.println("请求格式错误！请检查 JSON 请求体是否符合 DeepSeek API 文档。");
                    }

                    return Mono.error(new RuntimeException("AI模型分析失败: " + e.getMessage(), e)); // 重新抛出包含原始异常的运行时异常
                })
                .onErrorResume(Exception.class, e -> { // 捕获其他普通异常
                    System.err.println("AI模型分析时发生意外错误: " + e.getMessage());
                    e.printStackTrace();
                    return Mono.error(new RuntimeException("AI模型分析失败: " + e.getMessage(), e));
                });
    }

    private AIAnalysisResult parseAIResponse(JsonNode jsonResponse) {
        AIAnalysisResult result = new AIAnalysisResult();
        try {
            // 打印成功响应的原始 JSON，方便调试
            System.out.println("DeepSeek API Success Response: " + jsonResponse.toPrettyString());

            JsonNode choices = jsonResponse.get("choices");
            if (choices != null && choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).get("message");
                if (message != null && message.has("content")) {
                    String content = message.get("content").asText();
                    result.setSummary(content);
                } else {
                    System.err.println("DeepSeek API 响应中'message'或'content'字段缺失或为空.");
                }
            } else {
                System.err.println("DeepSeek API 响应中'choices'字段缺失、为空或不是数组.");
            }
        } catch (Exception e) {
            System.err.println("解析AI响应失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }

    // AI测试方法
    public void testAnalysis() {
        String demoText = "人工智能的发展对社会影响巨大。";
        anlyzeText(demoText).subscribe(result -> {
            System.out.println("AI 分析完成！");
            System.out.println(result);
        }, error -> {
            System.err.println("AI 分析过程中发生错误: " + error.getMessage());
        });
    }
}