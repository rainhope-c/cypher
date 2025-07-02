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
        请对以下所有事件内容进行分析，提取关键词，并以如下 JSON 格式返回：

        输入格式：
        [
            {
                "title": "事件标题1",
                "url": "链接1",
                "time": "时间1",
                "from": "来源1",
                "summary": "摘要内容1"
            },
            {
                "title": "事件标题2",
                "url": "链接2",
                "time": "时间2",
                "from": "来源2",
                "summary": "摘要内容2"
            }...
        ]


        输出格式：
        [
            {
            "title": "事件标题1",
            "url": "链接1",
            "time": "时间1",
            "from": "来源1",
            "summary": "摘要内容1"
             //前面保留原文
            "keywords": ["关键词1", "关键词2"],
            "sentiment":"正面/中立/负面”, //此处请根据新闻内容选择这三个情绪之间一个即可
            "tag":"民生/时政/财经/科技/文娱/灾害/环保/军事" //此处请直接给出新闻的分类即可
            "event_analysis": "对事件的简要分析" //只需要关于事件的分析，尽量多说一点话车轱辘话也行，不需要给与情绪和tag分析相关的内容
            },
            {
            "title": "事件标题2",
            "url": "链接2",
            "time": "时间2",
            "from": "来源2",
            "summary": "摘要内容2"
            //前面保留原文
            "keywords": ["关键词1", "关键词2"],
            "sentiment":"正面/中立/负面”, //此处请根据新闻内容选择这三个情绪之间一个即可
            "tag":"民生/时政/财经/科技/文娱/灾害/环保/军事" //此处请直接给出新闻的分类即可
            "event_analysis": "对事件的简要分析" //只需要关于事件的分析，尽量多说一点话车轱辘话也行，不需要给与情绪和tag分析相关的内容
            }....
        ]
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

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private static final Path OUTPUT_DIR = Paths.get("src/main/resources/out");
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public AIAnalysisResult parseStructuredAIResponse(JsonNode jsonResponse) {
        AIAnalysisResult result = new AIAnalysisResult();
        try {
            JsonNode contentNode = jsonResponse.at("/choices/0/message/content");
            if (contentNode == null || contentNode.isMissingNode() || !contentNode.isTextual()) {
                System.out.println("AI还未返回内容，可能正在处理中...");
                // 可选：展示loading提示 / 设置状态标志
            }
            if (contentNode != null && contentNode.isTextual()) {
                String content = contentNode.asText().trim();
                // 打印原始返回内容
                System.out.println("原始返回内容:\n" + content);

                // 如果是 markdown 代码块，去掉前后的 ```json 或 ```
                if (content.startsWith("```")) {
                    content = content.replaceFirst("^```[a-zA-Z]*\\s*", "")
                            .replaceFirst("```$", "").trim();
                }


                if (!Files.exists(OUTPUT_DIR)) {
                    Files.createDirectories(OUTPUT_DIR);
                }

                // 准备文件名和路径
                String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
                Path filePath = OUTPUT_DIR.resolve("ai-" + timestamp + ".json");

                // 解析并写入文件
                JsonNode parsedJson = objectMapper.readTree(content);
                objectMapper.writeValue(filePath.toFile(), parsedJson);

                System.out.println("AI 原始 JSON 响应已成功保存到: " + filePath);
            } else {
                System.err.println("未找到有效的 content 字段，跳过保存。");
            }
        } catch (IOException e) {
            System.err.println("保存 JSON 文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("结构化 JSON 解析失败：" + e.getMessage());
            e.printStackTrace();
        }
        return result;
    }


    public void testStructuredAnalysis() {
        String jsonContent = null;
        String resourceName = "crawl/cnNews20250702.json";
        try {
            ClassPathResource resource = new ClassPathResource(resourceName);
            try (InputStream inputStream = resource.getInputStream()) {
                if (inputStream == null) {
                    throw new IOException("Resource not found: " + resourceName);
                }
                jsonContent = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
                System.out.println("成功从类路径读取到 JSON 内容，准备调用AI分析...");

                // **【核心修复】调用分析方法并阻塞等待结果**
                AIAnalysisResult result = this.analyzeStructuredText(jsonContent).block();

                // 可选：打印收到的结果，确认整个流程走完
                if (result != null) {
                    System.out.println("AI分析流程执行完毕。");
                    // 你可以在这里添加对 result 对象的进一步处理
                } else {
                    System.out.println("AI分析流程执行完毕，但未返回有效结果。");
                }

            }
        } catch (IOException e) {
            System.err.println("读取或处理 JSON 文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            // block() 可能会抛出运行时异常，例如网络请求失败后
            System.err.println("调用AI分析时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

