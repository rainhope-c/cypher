package com.example.Cypher.spider;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SpiderNews {
    // Getters and Setters
    private String title;
    private String source;
    private String date;
    private String content;
    private String url;

    public SpiderNews() {}
    public SpiderNews(String title, String source, String time, String content, String url) {
        this.title = title;
        this.source = source;
        this.date = time;
        this.content = content;
        this.url = url;
    }

}

