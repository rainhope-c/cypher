package com.example.Cypher.controller;

import com.example.Cypher.repository.NewsInsertRepository;
import org.bson.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/news/insert")
public class NewsInsertController {

    private final NewsInsertRepository newsInsertRepository;

    public NewsInsertController(NewsInsertRepository newsInsertRepository) {
        this.newsInsertRepository = newsInsertRepository;
    }

    /**
     * 插入新闻数据（JSON -> Document）
     */
    @PostMapping
    public String insertNews(@RequestBody Map<String, Object> requestBody) {
        System.out.println("接收到插入请求: " + requestBody);

        Document doc = new Document();

        // 将 Map 中的键值对全部写入 Document
        for (Map.Entry<String, Object> entry : requestBody.entrySet()) {
            doc.append(entry.getKey(), entry.getValue());
        }

        String insertedId = newsInsertRepository.insertNews(doc);
        return insertedId != null ? "插入成功，ID: " + insertedId : "插入失败";
    }
}
