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
    private String summary;//摘要
    private List<String> keywords = new ArrayList<>();

    public void addKeyword(String keyword) {
        if (this.keywords == null) {
            this.keywords = new ArrayList<>();
        }
        this.keywords.add(keyword);
    }

}