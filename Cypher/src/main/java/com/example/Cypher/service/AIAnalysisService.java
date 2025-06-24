package com.example.Cypher.service;

import com.example.Cypher.model.HotTopic; // 假设你需要分析的热点数据是 HotTopic
import com.example.Cypher.model.AIAnalysisResult; // 新增的AI分析结果实体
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
        requestBody.put("text", text);//根据大模型ai添加需要的参数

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
        if (jsonResponse != null && "success".equals(jsonResponse.get("status").asText())) {
            JsonNode resultsNode = jsonResponse.get("results");
            if (resultsNode != null) {
                // 示例：解析情感
                if (resultsNode.has("sentiment")) {
                    //result.setSentiment(resultsNode.get("sentiment").asText());
                }
                // 示例：解析摘要
                if (resultsNode.has("summary")) {
                    //result.setSummary(resultsNode.get("summary").asText());
                }
                // 示例：解析关键词 (假设是JSON数组)
                if (resultsNode.has("keywords") && resultsNode.get("keywords").isArray()) {
                    resultsNode.get("keywords").forEach(keywordNode -> {
                        //result.addKeyword(keywordNode.asText());
                    });
                }
                // 根据你的大模型实际返回结构，继续解析其他字段，例如实体、主题等
            }
        }
        return result;
    }
}
