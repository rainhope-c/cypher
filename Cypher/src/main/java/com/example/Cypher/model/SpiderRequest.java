package com.example.Cypher.model;

import java.time.LocalDateTime;

public class SpiderRequest {
    private String title; // 热点标题
    private String keyword; // 关联关键词
    private String from;//来源
    private LocalDateTime publishTime; // 发布时间或热点产生时间
    private String sourceUrl; // 原始链接
    private String summary; // 摘要

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getTitle() { return title; }
    public void setSources(String title) { this.title = this.title; }
}
