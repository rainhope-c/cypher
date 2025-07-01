package com.example.mongodemo.controller;

import org.springframework.web.bind.annotation.*;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "欢迎使用新闻管理系统API！请访问 /api/news 获取新闻数据";
    }
}