package com.example.elastic.controller;

import com.example.elastic.service.GetDataByTagService;
import com.example.model.News;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/elastic")
public class ElasticSearchController {

    @Autowired
    private GetDataByTagService getDataByTagService;

    //按照tag进行搜索
    @GetMapping("/searchByTag")
    public List<News> searchByTag(@RequestParam String tag) throws IOException {
        return getDataByTagService.searchByTag(tag);
    }

    //es聚合查询
//     ElasticSearchController.java 添加新方法
    @GetMapping("/sentimentStats")
    public Map<String, Long> getSentimentStats(@RequestParam String tag) throws IOException {
        return getDataByTagService.getSentimentStatsByTag(tag);
    }
    //聚合查询2

}