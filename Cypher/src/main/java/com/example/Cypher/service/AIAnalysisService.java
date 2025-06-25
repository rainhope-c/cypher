package com.example.Cypher.service;

import com.example.Cypher.model.HotTopic; // 假设你需要分析的热点数据是 HotTopic
import com.example.Cypher.model.AIAnalysisResult; // 新增的AI分析结果实体
import com.fasterxml.jackson.databind.node.ArrayNode;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
public class AIAnalysisService {
    @Value("${ai.model.api.url}")
    private String aiApiUrl;
    @Value("${ai.model.api.key}")
    private String aiApiKey;
    @Value("${ai.model.name:deepseek-chat}")
    private String aiModelName;

    private WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();//json处理

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .baseUrl(aiApiUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiApiKey)
                .build();
    }

    /*
      调用AI大模型分析单个文本数据
      @param text 要分析的文本
     * @return 包含AI分析结果的 Mono (异步响应)
     */

    public Mono<AIAnalysisResult> anlyzeText(String text){
        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiModelName);
        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode userMessage = objectMapper.createObjectNode();
        userMessage.put("role", "user");
        userMessage.put("content", text);
        messages.add(userMessage);

        requestBody.set("messages", messages);


        return webClient.post()
                .bodyValue(requestBody.toString())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::parseAIResponse) // 解析AI响应，转换为自定义的 AIAnalysisResult 对象
                .onErrorResume(e -> {
                    System.err.println("AI模型分析失败: " + e.getMessage());
                    // 返回一个空的或默认的 AIAnalysisResult
                    return Mono.empty(); // 或者 Mono.just(new AIAnalysisResult());
                });
    }

    private AIAnalysisResult parseAIResponse(JsonNode jsonResponse) {
        AIAnalysisResult result = new AIAnalysisResult();
        try {
            JsonNode choices = jsonResponse.get("choices");
            if (choices != null && choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).get("message");
                if (message != null && message.has("content")) {
                    String content = message.get("content").asText();

                    // 你可以做简单 NLP 处理提取关键词、情感等，或者先直接存内容
                    result.setSummary(content);
                }
            }
        } catch (Exception e) {
            System.err.println("解析失败：" + e.getMessage());
        }
        return result;
    }

    //ai测试方法
    public void testAnalysis() {
        String demoText = "人工智能的发展对社会影响巨大。";
        anlyzeText(demoText).subscribe(result -> {
            System.out.println("AI 分析完成！");
            System.out.println(result);
        });
    }
}
