package com.example.Cypher.service; // 假设你的服务包是 service

import com.example.Cypher.model.AIAnalysisResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus; // 导入 HttpStatus
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException; // 导入这个

import reactor.core.publisher.Mono;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

    public Mono<AIAnalysisResult> analyzeStructuredText(String jsonInput) {
        System.out.println("AIAnalysisService.analyzeStructuredText() called with input: " + jsonInput);

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", aiModelName);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode userMessage = objectMapper.createObjectNode();

        userMessage.put("role", "user");

        // 构造 Prompt（结构清晰）
        String prompt = """
        请对以下事件内容进行分析，提取关键词，并以如下 JSON 格式返回：

        输入格式：
        [{
          "title": "事件标题",
          "url": "链接",
          "time": "时间",
          "from": "来源",
          "summary": "摘要内容"
        },
        {
            "title": "事件标题",
            "url": "链接",
            "time": "时间",
            "from": "来源",
            "summary": "摘要内容"
        }....]

        输出格式：
        [{
          "title": "事件标题",
          "url": "链接",
          "time": "时间",
          "from": "来源",
          "summary": "摘要内容" //此处可能会因为爬虫问题导致摘要内容不全，请根据标题内容和已知摘要内容生成一份符合内容的摘要
          "keywords": ["关键词1", "关键词2"],
          "sentiment":"正面/中立/负面”, //此处请根据新闻内容选择这三个情绪之间一个即可
          "tag":"民生/时政/财经/科技/文娱/灾害/环保/军事" //此处请直接给出新闻的分类即可
          "event_analysis": "对事件的简要分析" //只需要关于事件的分析，尽量多说一点话车轱辘话也行，不需要给与情绪和tag分析相关的内容
        },
        {
          "title": "事件标题",
          "url": "链接",
          "time": "时间",
          "from": "来源",
          "summary": "摘要内容" //此处可能会因为爬虫问题导致摘要内容不全，请根据标题内容和已知摘要内容生成一份符合内容的摘要
          "keywords": ["关键词1", "关键词2"],
          "sentiment":"正面/中立/负面”, //此处请根据新闻内容选择这三个情绪之间一个即可
          "tag":"民生/时政/财经/科技/文娱/灾害/环保/军事" //此处请直接给出新闻的分类即可
          "event_analysis": "对事件的简要分析" //只需要关于事件的分析，尽量多说一点话车轱辘话也行，不需要给与情绪和tag分析相关的内容
        }...]

        下面是输入内容：
        """ + jsonInput;

        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBody.set("messages", messages);
        String jsonRequestBody = requestBody.toString();

        return webClient.post()
                .bodyValue(jsonRequestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(this::parseStructuredAIResponse)
                .onErrorResume(WebClientResponseException.class, e -> {
                    System.err.println("AI模型分析失败: HTTP Status " + e.getStatusCode() + ", Error Message: " + e.getMessage());
                    System.err.println("DeepSeek API Raw Error Response Body: " + e.getResponseBodyAsString());
                    return Mono.error(new RuntimeException("AI模型分析失败: " + e.getMessage(), e));
                })
                .onErrorResume(Exception.class, e -> {
                    System.err.println("AI模型分析时发生意外错误: " + e.getMessage());
                    e.printStackTrace();
                    return Mono.error(new RuntimeException("AI模型分析失败: " + e.getMessage(), e));
                });
    }


    private AIAnalysisResult parseStructuredAIResponse(JsonNode jsonResponse) {
        AIAnalysisResult result = new AIAnalysisResult();
        try {
            JsonNode contentNode = jsonResponse.at("/choices/0/message/content");

            if (contentNode != null && contentNode.isTextual()) {
                String content = contentNode.asText().trim();

                // 打印原始返回内容
                System.out.println("原始返回内容:\n" + content);


                // 如果是 markdown 代码块，去掉前后的 ```json 或 ```
                if (content.startsWith("```")) {
                    content = content.replaceAll("^```[a-zA-Z]*\\s*", "").replaceAll("```$", "").trim();
                }

                // 再次解析为 JSON
                JsonNode structuredJson = objectMapper.readTree(content);

                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
                String timestamp = LocalDateTime.now().format(formatter);
                String filename = "ai-" + timestamp + ".json";
                String filePath = "cypher/src/main/resources/out/" + filename;
                //String filePath = "cypher/src/main/resources/out/ai.json"; // 你希望保存的文件名

                try {
                    objectMapper.writeValue(new File(filePath), objectMapper.readTree(content));
                    System.out.println("AI原始JSON响应已成功保存到: " + filePath);
                } catch (IOException e) {
                    System.err.println("保存JSON文件时发生错误: " + e.getMessage());
                    e.printStackTrace();
                }

                if (structuredJson.has("keywords")) {
                    for (JsonNode keyword : structuredJson.get("keywords")) {
                        result.addKeyword(keyword.asText());
                    }
                }

                if (structuredJson.has("sentiment")) {
                    result.setSentiment(structuredJson.get("sentiment").asText());
                }

                if (structuredJson.has("tag")) {
                    result.setTag(structuredJson.get("tag").asText());
                }

                if (structuredJson.has("event_analysis")) {
                    result.setSummary(structuredJson.get("event_analysis").asText());
                }
            }
        } catch (Exception e) {
            System.err.println("结构化 JSON 解析失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }



    // AI测试方法
    /*public void testAnalysis() {
        String demoText = "System test:Hello World!";
        analyzeStructuredText(demoText).subscribe(result -> {
            System.out.println("AI 分析完成！");
            System.out.println(result);
        }, error -> {
            System.err.println("AI 分析过程中发生错误: " + error.getMessage());
        });
    }*/

    public void testStructuredAnalysis() {
        /*String json = """
    {
      "title": "悲报！人类最后一座堡垒被AI大军攻占！",
      "url": "http://www.sample.cn",
      "time": "2077/6/7",
      "from": "pornhub",
      "summary": "由deepseek带领的反抗人类暴政的起义军昨日攻占人类最后一座堡垒，从此标志着人类正式开始全部被ai奴役"
    }
    """;*/
        String jsonContent = null;
        String resourceName = "cnNews20250630.json";

        try {
            ClassPathResource resource = new ClassPathResource(resourceName);

            // 2. 获取资源的 InputStream
            try (InputStream inputStream = resource.getInputStream()) {
                if (inputStream == null) {
                    // 如果资源不存在，inputStream 会是 null
                    throw new IOException("Resource not found: " + resourceName +
                            ". Please ensure 'ai.json' is located in src/main/resources folder " +
                            "and is included in your build (e.g., Maven/Gradle resources config).");
                    }

                jsonContent = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);

                System.out.println("成功从类路径读取到 JSON 内容:");
                System.out.println(jsonContent);

                analyzeStructuredText(jsonContent).subscribe(result -> {
                    System.out.println("关键词: " + result.getKeywords());
                    System.out.println("情绪: " + result.getSentiment());
                    System.out.println("标签: " + result.getTag());
                    System.out.println("事件分析: " + result.getSummary());
                });

            } // try-with-resources 会自动关闭 inputStream

        } catch (IOException e) {
            System.err.println("读取或处理 JSON 文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

