package com.example.Cypher.repository;

import com.example.Cypher.repository.NewsRepository;
import com.example.Cypher.model.News;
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
import java.util.List;
import java.util.Date;


@Repository
public class NewsRepository {

    private final MongoCollection<Document> collection;

    public NewsRepository(MongoClient mongoClient) {
        MongoDatabase database = mongoClient.getDatabase("cypher_db");
        this.collection = database.getCollection("news");
        System.out.println("NewsRepository 初始化完成，连接集合: " + collection.getNamespace());
    }
    //插入新数据
    public String insertNews(Document newsData) {
        try {
            if (!newsData.containsKey("_id")) {
                newsData.append("_id", new ObjectId());
            }
            newsData.append("create_time", new Date());

            collection.insertOne(newsData);
            System.out.println("新闻插入成功，ID: " + newsData.get("_id"));
            return newsData.get("_id").toString();
        } catch (Exception e) {
            System.err.println("插入新闻失败: " + e.getMessage());
            return null;
        }
    }
    //查询所有新闻（转换为 News 对象）
    public List<News> findAllNews() {
        System.out.println("\n=== 开始查询所有新闻 ===");
        List<News> newsList = new ArrayList<>();
        JsonWriterSettings prettyPrint = JsonWriterSettings.builder().indent(true).build();

        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            while (cursor.hasNext()) {
                try {
                    Document doc = cursor.next();
                    News news = convertDocumentToNews(doc);

                    newsList.add(news);
                } catch (Exception e) {
                    System.err.println("处理单个文档时出错:" + e.getMessage());
                }
            }

            System.out.printf("共获取 %d 条新闻数据\n", newsList.size());

        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
        }

        return newsList;
    }

    /**
     * 转换 Document → News（适配新结构）
     */
    private News convertDocumentToNews(Document doc) {
        News news = new News();

        // 设置 ID
        Object idObj = doc.get("_id");
        if (idObj instanceof ObjectId) {
            news.setId((ObjectId) idObj);
        }

        news.setTitle(getStringOrNull(doc, "title"));
        news.setUrl(getStringOrNull(doc, "url"));
        news.setTime(getStringOrNull(doc, "time"));
        news.setFrom(getStringOrNull(doc, "from"));
        news.setSummary(getStringOrNull(doc, "summary"));

        // 可空处理
        news.setKeywords(doc.getList("keywords", String.class, new ArrayList<>()));
        news.setSentiment(getStringOrNull(doc, "sentiment"));
        news.setTag(getStringOrNull(doc, "tag"));
        news.setEvent_analysis(getStringOrNull(doc, "event_analysis"));

        return news;
    }

    /**
     * 安全获取字符串字段
     */
    private String getStringOrNull(Document doc, String key) {
        return doc.containsKey(key) ? doc.getString(key) : null;
    }

    /**
     * 将 News 对象输出为 JSON 字符串（调试用）
     */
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