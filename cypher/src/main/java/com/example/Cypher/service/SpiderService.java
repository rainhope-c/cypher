package com.example.Cypher.service;

import com.example.Cypher.spider.sina;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import static com.example.Cypher.spider.chinaNews.getDayNews;

@Service
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class SpiderService {
    @Autowired
    private sina sina;

    @PostMapping("/start_Spider")
    public ResponseEntity<Map<String, Object>> Spider() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 构建昨天和今天的时间区间
            LocalDate today = LocalDate.now();
            LocalDate yesterday = today.minusDays(1);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            String startDate = yesterday.format(formatter);
            String endDate = today.format(formatter);

            // 调用爬虫服务
            getDayNews(startDate, endDate);
            //com.example.Cypher.spider.sina.Spider_Sina(startDate, endDate);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace(); // 建议用 Logger 替代
            return ResponseEntity.status(500).body(result);
        }
    }
}

