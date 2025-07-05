package com.example.Cypher.repository;

import com.example.Cypher.model.Timeline;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.json.JsonWriterSettings;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Repository
public class TimelineRepository {

    private final MongoCollection<Document> collection;
    private final JsonWriterSettings prettyPrint = JsonWriterSettings.builder().indent(true).build();

    public TimelineRepository(MongoClient mongoClient) {
        MongoDatabase database = mongoClient.getDatabase("cypher_db");
        this.collection = database.getCollection("timeline");
        System.out.println("TimelineRepository 初始化完成，连接集合: " + collection.getNamespace());
    }

    // 插入新时间线数据
    public String insertTimeline(Document timelineData) {
        try {
            if (!timelineData.containsKey("_id")) {
                timelineData.append("_id", new ObjectId());
            }
            timelineData.append("create_time", new Date());

            collection.insertOne(timelineData);
            System.out.println("时间线插入成功，ID: " + timelineData.get("_id"));
            return timelineData.get("_id").toString();
        } catch (Exception e) {
            System.err.println("插入时间线失败: " + e.getMessage());
            return null;
        }
    }

    // 查询所有时间线（转换为 Timeline 对象）
    public List<Timeline> findAllTimelines() {
        System.out.println("\n=== 开始查询所有时间线 ===");
        List<Timeline> timelineList = new ArrayList<>();

        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            while (cursor.hasNext()) {
                try {
                    Document doc = cursor.next();
                    Timeline timeline = convertDocumentToTimeline(doc);
                    timelineList.add(timeline);
                } catch (Exception e) {
                    System.err.println("处理单个文档时出错:" + e.getMessage());
                }
            }

            System.out.printf("共获取 %d 条时间线数据\n", timelineList.size());

        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
        }

        return timelineList;
    }

    /**
     * 转换 Document → Timeline
     */
    private Timeline convertDocumentToTimeline(Document doc) {
        Timeline timeline = new Timeline();

        // 设置 ID
        Object idObj = doc.get("_id");
        if (idObj instanceof ObjectId) {
            timeline.setId((ObjectId) idObj);
        }

        timeline.setTitle(getStringOrNull(doc, "title"));

        // 处理 events 数组
        List<Document> eventDocs = doc.getList("events", Document.class, new ArrayList<>());
        List<Timeline.Event> events = new ArrayList<>();

        for (Document eventDoc : eventDocs) {
            Timeline.Event event = new Timeline.Event();
            event.setStage(getStringOrNull(eventDoc, "stage"));
            event.setSummary(getStringOrNull(eventDoc, "summary"));
            event.setTime(getStringOrNull(eventDoc, "time"));
            events.add(event);
        }

        timeline.setEvents(events);

        return timeline;
    }

    /**
     * 安全获取字符串字段
     */
    private String getStringOrNull(Document doc, String key) {
        return doc.containsKey(key) ? doc.getString(key) : null;
    }

    /**
     * 将 Timeline 对象输出为 JSON 字符串（调试用）
     */
    private String toJson(Timeline timeline) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(timeline);
        } catch (Exception e) {
            return "序列化失败: " + e.getMessage();
        }
    }
}