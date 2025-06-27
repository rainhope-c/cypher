package com.example.Cypher.service;

import com.example.Cypher.spider.sina;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class SpiderService {

    LocalDate today = LocalDate.now();
    LocalDate yesterday = today.minusDays(1);
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    String endDate = today.format(formatter);
    String startDate = yesterday.format(formatter);

    public boolean runSpider() {
        try {
            sina.Spider_Sina(startDate, endDate);
            return true;
        } catch (Exception e) {
            e.printStackTrace(); // 生产环境中建议用日志框架
            return false;
        }
    }
}

