package com.example.Cypher.service;

import com.example.Cypher.controller.JsonController;
import com.example.Cypher.spider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;


@Service
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class SpiderService {
    private chinaNews chinaNews;
    private chinaNews_optimized chinaNews_optimized;
    private ifeng ifeng;
    private ifeng_optimized ifeng_optimized;
    private sina sina;
    private sina_optimized sina_optimized;
    private people people;
    private people_optimized people_optimized;
    private weibo weibo;

    @Autowired
    private AIAnalysisService aiAnalysisService;
    @Autowired
    private AITime aiTime;
    @Autowired
    private JsonController jsonController;


    @PostMapping("/start_Spider")
    public ResponseEntity<Map<String, Object>> Spider() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调用爬虫服务
            /*String filepath1 = com.example.Cypher.spider.chinaNews.update();
            System.out.println( "<UNK>" + filepath1 );
            aiAnalysisService.testStructuredAnalysis(filepath1);
            String filepath2 = com.example.Cypher.spider.ifeng.update();
            System.out.println( "<UNK>" + filepath2 );
            aiAnalysisService.testStructuredAnalysis(filepath2);
            String filepath3 = com.example.Cypher.spider.sina.update();
            System.out.println( "<UNK>" + filepath3 );
            aiAnalysisService.testStructuredAnalysis(filepath3);
            String filepath4 = com.example.Cypher.spider.people.update();
            System.out.println( "<UNK>" + filepath4 );
            aiAnalysisService.testStructuredAnalysis(filepath4);*/

            String filepath5 = com.example.Cypher.spider.weibo.toFile();
            String temp_path1=filepath5+"(1).json";
            String temp_path2 =filepath5+"(2).json";
            jsonController.splitJsonArrayFile(filepath5, temp_path1, temp_path2);
            aiTime.testStructuredAnalysis(temp_path1);
            aiTime.testStructuredAnalysis(temp_path2);
            String filepath1,filepath2,filepath3,filepath4;
            try{
                filepath1 = com.example.Cypher.spider.chinaNews_optimized.update();
            }finally {
                com.example.Cypher.spider.chinaNews_optimized.shutdown();
            }
            aiAnalysisService.testStructuredAnalysis(filepath1);
            try{
                filepath2 = com.example.Cypher.spider.ifeng_optimized.update();
            }finally {
                com.example.Cypher.spider.ifeng_optimized.shutdown();
            }
            aiAnalysisService.testStructuredAnalysis(filepath2);
            try{
                filepath3 = com.example.Cypher.spider.people_optimized.update();
            }finally {
                com.example.Cypher.spider.people_optimized.shutdown();
            }
            aiAnalysisService.testStructuredAnalysis(filepath3);
            try{
                filepath4 = com.example.Cypher.spider.sina_optimized.update();
            }finally {
                com.example.Cypher.spider.sina_optimized.shutdown();
            }
            aiAnalysisService.testStructuredAnalysis(filepath4);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace(); // 建议用 Logger 替代
            return ResponseEntity.status(500).body(result);
        }
    }
}

