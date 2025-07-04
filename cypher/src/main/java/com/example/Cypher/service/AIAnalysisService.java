package com.example.Cypher.service; // 假设你的服务包是 service

import com.example.Cypher.config.MongoConfig;
import com.example.Cypher.model.AIAnalysisResult;
import com.example.Cypher.mongodb.MongoDBJsonImporter;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.mongodb.client.MongoClient;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException; // 导入这个

import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import reactor.util.retry.Retry;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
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

    public AIAnalysisService() {
        // 更推荐的连接池方式（默认最多连接 50）
        ConnectionProvider provider = ConnectionProvider.builder("fixed")
                .maxConnections(50)
                .build();

        HttpClient httpClient = HttpClient.create(provider)
                .compress(true) // 启用 gzip 压缩
                .responseTimeout(Duration.ofSeconds(30)) // 响应超时
                .keepAlive(true); // 长连接

        this.webClient = WebClient.builder()
                .baseUrl("https://api.deepseek.com") // 你的默认 API 地址
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    //使用方法
    // 手动创建MongoClient
    MongoConfig mongoConfig = new MongoConfig();
    MongoClient mongoClient = mongoConfig.mongoClient();
    // 创建依赖组件
    MongoDBJsonImporter importer = new MongoDBJsonImporter(mongoClient);
    DataImportService importService = new DataImportService(importer);
    // 测试文件路径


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
                请对以下所有事件内容进行分析，并严格按照以下JSON格式返回结果,输入数据可能有两种格式，请依照不同格式给出不同结果：
                
                输入数据格式1：
                [
                    {
                        "title": "事件标题",
                        "url": "链接",
                        "time": "时间",
                        "from": "来源",
                        "summary": "摘要内容（可能不完整）"
                    },
                    ...
                ]
                
                输出要求：
                1. 每个事件对象必须包含以下字段：
                   - 保留所有原始字段（title, url, time, from）
                   - `summary`：若原始摘要不完整，请基于标题和已有内容生成完整摘要
                   - `keywords`：提取3-5个核心关键词，格式为字符串数组
                   - `sentiment`：从【正面/中立/负面】三选一
                   - `tag`：从【民生/时政/财经/科技/文娱/灾害/环保/军事】中选择最匹配的分类
                   - `event_analysis`：对事件的深入分析（100-150字），仅分析事件本身，不涉及情绪和分类判断
                
                2. 格式要求：
                   - 严格输出纯JSON数组，无任何额外文本
                   - 确保JSON语法正确：双引号、逗号分隔、括号闭合
                   - 若数据量过大导致截断风险，优先保证前N条完整格式（N>=20）
                
                3. 内容要求：
                   - 摘要补全：用简洁语言概括事件核心（20-50字）
                   - 事件分析：侧重事件背景、影响和关联方，可包含重复表述
                   - 关键词：选择具代表性的实体名词和动词短语
                   - 情绪判断：基于事件内容客观评估
                   - 分类选择：根据事件主体性质确定
                
                输出示例1：
                [
                    {
                        "title": "示例标题",
                        "url": "https://example.com",
                        "time": "2023-01-01",
                        "from": "来源",
                        "summary": "补全后的完整摘要",
                        "keywords": ["关键词1", "关键词2"],
                        "sentiment": "中立",
                        "tag": "时政",
                        "event_analysis": "此处为详细事件分析..."
                    },
                    ...
                ]
                
                输入数据格式2：
                [
                    {
                        "name": "事件标题",
                        "summary": "分析内容，大概率按照时间轴划分"
                    },
                    ...
                ]
                
                输出要求：
                1.如果summary按照时间划分了各个时间段的情况，请生成输出，否则可以忽略
                2.summary可能有爬虫下来的冗余文字，帮我整理一下，并按照一下内容输出
                3.严格按照json数组格式输出内容
                
                输出格式示例2：
                    [
                      {
                        "title": "事件集名称",  // 事件集名称1
                        "events": [
                          {
                            "stage": "第一阶段",
                            "time": "time1",
                            "summary": "结合传入的summarry来总结，一句话即可"
                          },
                          {
                            "stage": "第二阶段",
                            "time": "time2",
                            "summary": "……"
                          },
                           ……
                        ]
                      }
                      ...
                    ]
                
                重要指令：
                1. 只输出JSON格式结果，不要任何说明文字
                2. 如遇截断风险，优先保证至少前20条完整输出
                3. 确保每个字段值都使用双引号包裹
                4. 严格校验JSON语法完整性
                
                以下是待处理数据：
                """ + jsonInput;

        userMessage.put("content", prompt);
        messages.add(userMessage);

        requestBody.set("messages", messages);
        String jsonRequestBody = requestBody.toString();

        return webClient.post()
                .bodyValue(jsonRequestBody)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .timeout(Duration.ofSeconds(30)) // 加个超时限制
                .retryWhen(
                        Retry.fixedDelay(3, Duration.ofSeconds(2))
                                .filter(throwable -> {
                                    // 可选：只对某些异常进行重试，比如连接断开、响应中止等
                                    return throwable instanceof reactor.netty.http.client.PrematureCloseException ||
                                            throwable instanceof java.io.IOException;
                                })
                                .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) ->
                                        retrySignal.failure() // 超出重试次数后抛出原始异常
                                )
                )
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
                try{
                    importService.importNewsData(String.valueOf(filePath));
                    System.out.println("已成功存入数据库");
                }catch(Exception e){
                    System.out.println("存入数据库失败");
                }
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




    public void testStructuredAnalysis(String filePath) {
        String jsonContent;
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new IOException("文件不存在: " + filePath);
            }

            try (InputStream inputStream = new FileInputStream(file)) {
                jsonContent = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
                System.out.println("成功从磁盘文件读取到 JSON 内容，准备调用AI分析...");
                AIAnalysisResult result = this.analyzeStructuredText(jsonContent).block();
                if (result != null) {
                    System.out.println("AI分析流程执行完毕。");
                } else {
                    System.out.println("AI分析流程执行完毕，但未返回有效结果。");
                }
            }
        } catch (IOException e) {
            System.err.println("读取或处理 JSON 文件时发生错误: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("调用AI分析时发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

