package com.example.Cypher.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "hot_topics")
public class HotTopic {      //热点事件类，在之后的开发中可以将爬虫到的信息及整理出的数据放在这里面
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title; // 热点标题
    private String keyword; // 关联关键词
    private Long viewCount; // 浏览量/热度
    private LocalDateTime publishTime; // 发布时间或热点产生时间
    private String sourceUrl; // 原始链接
    private String summary; // 摘要

    public HotTopic() {}

    public HotTopic(String title, String keyword, Long viewCount, LocalDateTime publishTime, String sourceUrl, String summary) {
        this.title = title;
        this.keyword = keyword;
        this.viewCount = viewCount;
        this.publishTime = publishTime;
        this.sourceUrl = sourceUrl;
        this.summary = summary;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Long getViewCount() { return viewCount; }
    public void setViewCount(Long viewCount) { this.viewCount = viewCount; }
    public LocalDateTime getPublishTime() { return publishTime; }
    public void setPublishTime(LocalDateTime publishTime) { this.publishTime = publishTime; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
