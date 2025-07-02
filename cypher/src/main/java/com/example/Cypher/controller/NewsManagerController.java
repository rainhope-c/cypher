package com.example.Cypher.controller;

import com.example.Cypher.repository.NewsManagerRepository;
import org.bson.Document;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/news/manager")
public class NewsManagerController {

    private final NewsManagerRepository newsManagerRepository;

    public NewsManagerController(NewsManagerRepository newsManagerRepository) {
        this.newsManagerRepository = newsManagerRepository;
    }

    //插入数据接口
    //输入数据信息
//    {
//        "title": "测试标题",
//            "url": "https://example.com",
//            "time": "2025年07月02日",
//            "from": "人民日报",
//            "summary": "测试摘要",
//            "keywords": ["测试", "关键词"],
//        "sentiment": "正面",
//            "tag": "测试"
//    }
    @PostMapping("/insert")
    public String insertNews(@RequestBody Map<String, Object> requestBody) {
        System.out.println("接收到插入请求: " + requestBody);

        Document doc = new Document();

        // 将 Map 中的键值对全部写入 Document
        for (Map.Entry<String, Object> entry : requestBody.entrySet()) {
            doc.append(entry.getKey(), entry.getValue());
        }

        String insertedId = newsManagerRepository.insertNews(doc);
        return insertedId != null ? "插入成功，ID: " + insertedId : "插入失败";
    }

    //删除数据接口
    //输入 数据的title
    //用户选择数据并点击删除->调用该接口并把数据的title传进来
    @DeleteMapping("/delete")
    public String deleteByTitle(@RequestParam("title") String title) {
        System.out.println("接收到删除请求，title: " + title);
        boolean success = newsManagerRepository.deleteNewsByTitle(title);
        return success ? "删除成功: " + title : "删除失败或未找到: " + title;
    }
    // 在 NewsManagerController 类中添加
    /**
     * 更新新闻接口
     * 输入:
     * {
     *     "title": "原标题",  // 用于查找要更新的新闻
     *     "updates": {
     *         "title": "新标题",
     *         "url": "新URL",
     *         "time": "新时间",
     *         "from": "新来源",
     *         "summary": "新摘要",
     *         "keywords": ["新","关键词"],
     *         "sentiment": "新情感",
     *         "tag": "新标签"
     *     }
     * }
     */
    @PutMapping("/update")
    public String updateNews(@RequestBody Map<String, Object> requestBody) {

        System.out.println("接收到更新请求: " + requestBody);

        String title = (String) requestBody.get("title");
        if (title == null || title.isEmpty()) {
            return "更新失败: 必须提供title参数";
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> updates = (Map<String, Object>) requestBody.get("updates");
        if (updates == null || updates.isEmpty()) {
            return "更新失败: 必须提供updates参数";
        }

        boolean success = newsManagerRepository.updateNewsByTitle(title, updates);
        return success ? "更新成功: " + title : "更新失败或未找到: " + title;
    }

}
