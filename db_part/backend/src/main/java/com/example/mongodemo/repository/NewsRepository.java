package com.example.mongodemo.repository;

import com.example.mongodemo.model.News;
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
import java.util.Optional;

@Repository
public class NewsRepository {

    private final MongoCollection<Document> collection;

    public NewsRepository(MongoClient mongoClient) {
        MongoDatabase database = mongoClient.getDatabase("cypher_db");
        this.collection = database.getCollection("news");
        System.out.println("NewsRepository初始化完成，连接集合: " + collection.getNamespace());
    }

    public News insertNews(News news) {
        Document doc = new Document()
                .append("date", news.getDate())
                .append("source", news.getSource())
                .append("title", news.getTitle())
                .append("content", news.getContent())
                .append("url", news.getUrl())
                .append("createdAt", new Date());

        collection.insertOne(doc);
        news.setId(doc.getObjectId("_id"));
        System.out.println("已插入新闻，ID: " + news.getId());
        return news;
    }

    public List<News> findAllNews() {
        System.out.println("\n=== 开始查询所有新闻 ===");
        long startTime = System.currentTimeMillis();

        List<News> newsList = new ArrayList<>();
        int processedCount = 0;
        int skippedCount = 0;

        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            System.out.println("开始遍历文档...");
            JsonWriterSettings prettyPrint = JsonWriterSettings.builder()
                    .indent(true)
                    .build();

            while (cursor.hasNext()) {
                try {
                    Document doc = cursor.next();
                    processedCount++;

                    // 打印原始文档
                    System.out.println("原始文档数据:\n" + doc.toJson(prettyPrint));

                    // 转换为News对象
                    News news = convertDocumentToNews(doc);

                    // 打印转换后的对象
                    System.out.println("转换后的News对象:\n" + toJson(news));
                    System.out.println("----------------------------");

                    newsList.add(news);
                } catch (Exception e) {
                    skippedCount++;
                    System.err.println("处理文档时出错: " + e.getMessage());
                }
            }

            System.out.printf("共查询到 %d 条新闻数据\n", newsList.size());
            System.out.printf("共处理 %d 条文档，成功 %d 条，跳过 %d 条\n",
                    processedCount, newsList.size(), skippedCount);

        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
        }

        return newsList;
    }

    private News convertDocumentToNews(Document doc) {
        News news = new News();

        // 安全处理ObjectId
        Object id = doc.get("_id");
        if (id instanceof ObjectId) {
            news.setId((ObjectId) id);
        } else {
            System.err.println("警告: _id字段类型异常: " + (id != null ? id.getClass() : "null"));
        }

        // 处理其他字段
        news.setDate(doc.getString("date"));
        news.setSource(doc.getString("source"));
        news.setTitle(Optional.ofNullable(doc.getString("title")).orElse("无标题"));
        news.setContent(Optional.ofNullable(doc.getString("content")).orElse(""));
        news.setUrl(Optional.ofNullable(doc.getString("url")).orElse("#"));

        // 处理日期字段
        Object createdAt = doc.get("createdAt");
        if (createdAt instanceof Date) {
            news.setCreatedAt((Date) createdAt);
        } else if (createdAt != null) {
            System.err.println("警告: createdAt字段类型异常: " + createdAt.getClass());
            news.setCreatedAt(new Date());
        }

        return news;
    }
    // 辅助方法：安全获取字符串字段
    private String getStringOrNull(Document doc, String key) {
        return doc.containsKey(key) ? doc.getString(key) : null;
    }


    public void deleteNews(String id) {
        System.out.println("正在删除新闻，ID: " + id);
        collection.deleteOne(new Document("_id", new ObjectId(id)));
        System.out.println("删除操作完成");
    }

    // 辅助方法：将对象转为JSON字符串
    private String toJson(News news) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
            return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(news);
        } catch (Exception e) {
            return "序列化失败: " + e.getMessage();
        }
    }
}