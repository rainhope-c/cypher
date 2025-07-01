package com.example.mongodemo.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;
import java.util.List;

@Data
@Document(collection = "articles")
@NoArgsConstructor
@AllArgsConstructor

// ✅ 指定字段的序列化顺序
@JsonPropertyOrder({
        "_id",
        "title",
        "url",
        "time",
        "from",
        "summary",
        "keywords",
        "sentiment",
        "tag",
        "trend"
})
public class News {

    @Id
    private ObjectId id;

    @Field("title")
    private String title;

    @Field("url")
    private String url;

    @Field("time")
    private String time;

    @Field("from")
    private String from;

    @Field("summary")
    private String summary;

    @Field("keywords")
    private List<String> keywords;

    @Field("sentiment")
    private String sentiment;

    @Field("tag")
    private String tag;

    @Field("trend")
    private String trend;



    public News(String id, String title, String url, String time, String from,
                String summary, List<String> keywords, String sentiment, String tag, String trend) {
        this.id = isValidObjectId(id) ? new ObjectId(id) : new ObjectId();
        this.title = title;
        this.url = url;
        this.time = time;
        this.from = from;
        this.summary = summary;
        this.keywords = keywords;
        this.sentiment = sentiment;
        this.tag = tag;
        this.trend = trend;
    }

    private boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }

}