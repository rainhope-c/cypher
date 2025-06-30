package com.example.mongodemo.model;

import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Data
@Document(collection = "articles")
public class News {

    @Id
    private ObjectId id;

    @Field("date")
    private String date;  // 日期字符串（可为空）

    @Field("source")
    private String source; // 新闻来源（可为空）

    @Field("title")
    private String title;  // 标题（可为空）

    @Field("content")
    private String content; // 内容（可为空）

    @Field("url")
    private String url;    // URL（可为空）

    @Field("createdAt")
    private Date createdAt = new Date(); // 自动填充创建时间

    // 全参数构造器
    public News(String id, String date, String source,
                String title, String content, String url) {
        this.id = isValidObjectId(id) ? new ObjectId(id) : new ObjectId(); // 自动生成新ID
        this.date = date;
        this.source = source;
        this.title = title;
        this.content = content;
        this.url = url;
    }
    private boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }

    // 无参构造器
    public News() {}

    // 便捷构建方法（可选）
    public static News of(String title, String url) {
        News news = new News();
        news.setTitle(title);
        news.setUrl(url);
        return news;
    }
}