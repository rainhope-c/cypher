package com.example.Cypher.controller;

import com.example.Cypher.model.News;
import com.example.Cypher.service.KeywordDataAnalysisService;
import com.example.Cypher.service.TagDataAnalysisService;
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
    private TagDataAnalysisService tagDataAnalysisService;

    @Autowired
    private KeywordDataAnalysisService keywordDataAnalysisService;

    //按照tag进行搜索
    //输入：tag 如时政
    //输出：tag下的新闻
    @GetMapping("/searchByTag")
    public List<News> searchByTag(@RequestParam String tag) throws IOException {
        return tagDataAnalysisService.searchByTag(tag);
    }

    //按照keyword进行搜索
    //输入keyword
    //输出keyword下的所有文本
    @GetMapping("/searchByKeyword")
    public List<News> searchByKeyword(@RequestParam String keyword) throws IOException {
        return keywordDataAnalysisService.searchByKeyword(keyword);
    }


    //es聚合查询 - 按tag获取情感统计
    //输入tag
    //输出情绪反应和数量
    @GetMapping("/sentimentStats")
    public Map<String, Long> getSentimentStats(@RequestParam String tag) throws IOException {
        return tagDataAnalysisService.getSentimentStatsByTag(tag);
    }

    //es聚合查询 - 按keyword获取情感统计
    //输入keyword
    //输出情绪反应和数量
    @GetMapping("/sentimentStatsByKeyword")
    public Map<String, Long> getSentimentStatsByKeyword(@RequestParam String keyword) throws IOException {
        return keywordDataAnalysisService.getSentimentStatsByKeyword(keyword);
    }

    //es聚合查询 - 按tag获取关键词统计
    //输入tag
    //输出tag下的keyword和数量
    @GetMapping("/keywordStats")
    public Map<String, Long> getKeywordStats(@RequestParam String tag) throws IOException {
        return tagDataAnalysisService.getKeywordStatsByTag(tag);
    }

    //es聚合查询 - 按keyword获取标签统计
    //输入keyword
    //输出keyword对应的tag及其数量
    @GetMapping("/tagStatsByKeyword")
    public Map<String, Long> getTagStatsByKeyword(@RequestParam String keyword) throws IOException {
        return keywordDataAnalysisService.getTagStatsByKeyword(keyword);
    }

    //es聚合查询 - 获取所有关键词统计
    //获取所有关键词 无输入
    //输出 所有文档的keyword
    @GetMapping("/allKeywordStats")
    public Map<String, Long> getAllKeywordStats() throws IOException {
        return keywordDataAnalysisService.getKeywordStats();
    }

    // es聚合查询keyword - 获取所有keyword
    //输入keyword
    //输出keyword对应的文档对应的keyword
    @GetMapping("/relatedKeywords")
    public Map<String, Long> getRelatedKeywords(@RequestParam String keyword) throws IOException {
        return keywordDataAnalysisService.getRelatedKeywords(keyword);
    }
    // es聚合查询tag - 获取7天内的文档数
    //输入tag
    //tag下的七天内的文档数
    @GetMapping("/getDocCountLast7DaysByTag")
    public Map<String, Long> getDocumentCountLast7DaysByTag(@RequestParam("tag") String tag) throws IOException {
        return tagDataAnalysisService.getDocumentCountLast7DaysByTag(tag);
    }

    //下面两个接口用于测试 请勿调用
    @GetMapping("/getCountByTime")
    public long getDocumentCountByTagAndTime(
            @RequestParam String tag,
            @RequestParam String time) throws IOException {
        return tagDataAnalysisService.getDocumentCountByTagAndTime(tag, time);
    }
    @GetMapping("/getCountByTag")
    public long getDocumentCountByTagAndTime(@RequestParam String tag) throws IOException {
        return tagDataAnalysisService.getTodayDocumentCountByTag(tag);
    }


}