package com.example.mongodemo.controller;

import com.example.mongodemo.model.News;
import com.example.mongodemo.repository.NewsRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/news") // 接收api地址
public class NewsController {
    private final NewsRepository newsRepository;

    public NewsController(NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

//    @PostMapping
//    public News createNews(@RequestBody News news) {
//        return newsRepository.insertNews(news);
//    }

    @GetMapping
    public List<News> getAllNews() {
        System.out.println("方法被调用了！"); // 添加日志
        return newsRepository.findAllNews();
    }

}