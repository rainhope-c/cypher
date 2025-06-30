package com.example.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Document(collection = "test_collection")
public class Article {

    @Id
    private String id;

    private String title;
    private String source;
    private String date;     // 注意：你是字符串日期如“2025年06月01日 08:00”
    private String content;
    private String url;
    private Date createdAt;
}
