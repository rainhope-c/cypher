package com.example.Cypher.service;

import com.example.Cypher.model.HotTopic;
import com.example.Cypher.model.SpiderRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Async;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service

public class SpiderService {/////////////////此处代码未完善，还需要基于爬虫进行改进
    @Autowired
    private HotTopicService hotTopicService;

    public String submitCrawlTask(SpiderRequest request){
        String taskId= "SPIDER-" + System.currentTimeMillis();
        executeSpiderAsync(request, taskId);
        return taskId;
    }

    @Async
    public void executeSpiderAsync(SpiderRequest request, String taskId) {
        try {
            // 构建爬虫命令，例如调用 Python 脚本
            // 假设你的 Python 爬虫脚本在项目外部，例如 /opt/my_spider/main.py
            // 并且它接受关键词作为参数，例如：python /opt/my_spider/main.py --keyword 舆情热点
            List<String> command = new ArrayList<>();
            command.add("python");
            command.add("/path/to/your/spider_script.py"); // 替换为你的爬虫脚本路径
            command.add("--keyword");
            command.add(request.getKeyword());
            // 根据 SpiderRequest 的其他参数添加更多命令行参数

            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true); // 合并标准错误和标准输出流

            Process process = pb.start(); // 启动外部进程

            // 读取爬虫的输出，这可能包含爬虫执行日志或完成信号
            // 如果爬虫直接打印JSON结果到标准输出，这里可以捕获并解析
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuilder output = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                // System.out.println("Spider Output: " + line); // 打印爬虫输出日志
            }

            int exitCode = process.waitFor(); // 等待爬虫进程完成
            System.out.println("爬虫任务 " + taskId + " 完成，退出码: " + exitCode);
            System.out.println("爬虫原始输出:\n" + output.toString());

            // 假设爬虫会将结果通过某种方式回传给 Spring Boot，
            // 例如：爬虫将数据写入一个临时文件，或者直接调用 Spring Boot 的一个内部 API。
            // ⚠️ 这里是关键的数据回写点！

            // 示例：如果爬虫通过某种方式通知你它完成了爬取并将数据准备好了，
            // 或者爬虫直接将数据发送到这里（不推荐直接通过标准输出回传大量结构化数据）
            // 假设你的爬虫会将数据写入一个特定的JSON文件，然后这里来读取
            // 或者，更推荐的方式，爬虫直接调用一个你提供的内部API来回传数据（见下面方式二的“内部数据接收API”）

            // --- 示例数据回写：假设爬虫完成了，你可以调用 HotTopicService 来创建或更新热点数据 ---
            // 这里你需要解析爬虫的结果（无论它是从文件、API回调还是其他方式获得）
            // 假设你从某个地方获取到了一批 HotTopic 数据
            List<HotTopic> crawledHotTopics = parseSpiderOutput(output.toString()); // 你需要实现这个解析方法

            if (crawledHotTopics != null && !crawledHotTopics.isEmpty()) {
                //hotTopicService.saveAllHotTopics(crawledHotTopics);
                System.out.println("任务 " + taskId + ": 已成功将 " + crawledHotTopics.size() + " 条数据存入数据库。");
            } else {
                System.out.println("任务 " + taskId + ": 爬虫未返回有效数据。");
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("爬虫任务 " + taskId + " 执行失败: " + e.getMessage());
            // 记录错误日志，更新任务状态等
        }
    }

    // 示例：解析爬虫输出，这部分需要根据你爬虫的实际输出格式来编写
    private List<HotTopic> parseSpiderOutput(String spiderOutput) {
        // 这里是一个占位符，你需要根据你的爬虫实际输出格式来解析
        // 例如，如果爬虫输出JSON，你可以使用 ObjectMapper (Jackson) 来解析
        // 或者如果爬虫写入了文件，你需要读取文件内容并解析
        List<HotTopic> hotTopics = new ArrayList<>();
        // 假设你的爬虫输出的每一行是一个简化版的热点数据
        // For demonstration, let's just create a dummy HotTopic
        if (spiderOutput.contains("SUCCESS")) { // 假设爬虫成功标志
            hotTopics.add(new HotTopic("示例热点标题 - " + System.currentTimeMillis(), "关键词", 1000L, LocalDateTime.now(), "http://example.com/spider-result", "这是一个爬取到的示例摘要。"));
        }
        return hotTopics;
    }
}
