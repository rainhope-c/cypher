package com.example.Cypher.model;

import lombok.Data; // 使用 Lombok 简化代码
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;
import java.util.ArrayList;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIAnalysisResult {
    private String sentiment;
    private String summary;
    private String tag;
    private List<String> keywords = new ArrayList<>();

    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }
    public void setTag(String tag) {
        this.tag = tag;
    }
    public void setSummary(String summary) {
        this.summary = summary;
    }
    public void addKeyword(String keyword) {
        this.keywords.add(keyword);
    }

    @Override
    public String toString() {
        return "情感: " + sentiment + "\n摘要: " + summary + "\n关键词: " + keywords;
    }
}