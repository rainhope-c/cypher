package com.example.Cypher.service;

import com.example.Cypher.config.MongoConfig;
import com.example.Cypher.mongodb.MongoDBJsonImporter;
import com.example.Cypher.spider.*;
import com.mongodb.client.MongoClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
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


@Service
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class SpiderService {
    private chinaNews chinaNews;
    private ifeng ifeng;
    private sina sina;
    private people people;
    private weibo weibo;

    @Autowired
    private AIAnalysisService aiAnalysisService;


    @PostMapping("/start_Spider")
    public ResponseEntity<Map<String, Object>> Spider() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 调用爬虫服务
            /*String filepath1 = chinaNews.update();
            System.out.println( "<UNK>" + filepath1 );
            aiAnalysisService.testStructuredAnalysis(filepath1);
            String filepath2 = ifeng.update();
            System.out.println( "<UNK>" + filepath2 );
            aiAnalysisService.testStructuredAnalysis(filepath2);
            String filepath3 = sina.update();
            System.out.println( "<UNK>" + filepath3 );
            aiAnalysisService.testStructuredAnalysis(filepath3);
            String filepath4 = people.update();
            System.out.println( "<UNK>" + filepath4 );
            aiAnalysisService.testStructuredAnalysis(filepath4);*/

            String filepath5 = weibo.toFile();
            aiAnalysisService.testStructuredAnalysis(filepath5);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace(); // 建议用 Logger 替代
            return ResponseEntity.status(500).body(result);
        }
    }
}

