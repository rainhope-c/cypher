package com.example.mongo.controller;

import com.example.model.News;
import com.example.mongo.repository.NewsRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news") // 接收api地址
public class NewsController {
    private final NewsRepository newsRepository;

    public NewsController(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }
    @GetMapping
    public List<News> getAllNews() {
        System.out.println("方法被调用了！"); // 添加日志
        return newsRepository.findAllNews();
    }

}