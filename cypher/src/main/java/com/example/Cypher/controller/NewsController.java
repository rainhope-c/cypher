package com.example.Cypher.controller;


import com.example.Cypher.model.News;
import com.example.Cypher.repository.NewsRepository;
import com.example.Cypher.spider.SpiderNews;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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