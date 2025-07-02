package com.example.Cypher.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public class NewsInsertRepositoryImpl implements NewsInsertRepository {

    private final MongoCollection<Document> collection;

    public NewsInsertRepositoryImpl(MongoClient mongoClient,
                                    @Value("${spring.data.mongodb.database}") String dbName) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        this.collection = database.getCollection("news");
        System.out.println("NewsInsertRepositoryImpl 初始化完成，集合名: news");
    }

    @Override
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
            e.printStackTrace();
            return null;
        }
    }
}
