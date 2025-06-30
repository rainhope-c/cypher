package com.example.mongodemo.controller;

import com.example.mongodemo.model.News;
import com.example.mongodemo.repository.NewsRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news") // 修改API路径
public class NewsController {


    private final NewsRepository newsRepository;

    public NewsController(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    @PostMapping
    public News createNews(@RequestBody News news) {
        return newsRepository.insertNews(news);
    }

    @GetMapping
    public List<News> getAllNews() {
        System.out.println("方法被调用了！"); // 添加日志
        return newsRepository.findAllNews();
//        List<News> testData = List.of(
//                new News("507f1f77bcf86cd799439011", "2023-01-01", "1", "测试来源", "内容", "https://example.com"),
//                new News("507f1f77bcf86cd799439012", "2023-01-02", "另一个标题", "另一个来源", "更多内容", "https://example.org")
//        );
//        System.out.println("即将返回的数据：" + testData); // 添加这行
//        return testData;
    }


    @DeleteMapping("/{id}")
    public void deleteNews(@PathVariable String id) {
        newsRepository.deleteNews(id);
    }
}