package com.example.mongodemo.config;

import java.util.ArrayList;
import java.util.List;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.CreateCollectionOptions;
import com.mongodb.client.model.ValidationOptions;
import com.mongodb.client.model.ValidationLevel;
import org.bson.Document;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {

    @Bean
    public MongoClient mongoClient() {
        System.out.println("正在初始化MongoDB连接...");
        MongoClient client = MongoClients.create("mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin");
        initNewsCollection(client);
        return client;
    }

//    private void initNewsCollection(MongoClient client) {
//        MongoDatabase db = client.getDatabase("cypher_db");
//
//        // 调试信息：打印所有集合
//        List<String> collections = db.listCollectionNames().into(new ArrayList<>());
//        System.out.println("当前数据库所有集合: " + collections);
//        System.out.println("news集合是否存在: " + collections.contains("news"));
//
//        // 仅当集合不存在时创建
//        if (!collections.contains("news")) {
//            System.out.println("正在创建news集合...");
//
//            // 定义更宽松的JSON Schema验证规则
//            Document validationRules = new Document("$jsonSchema", new Document()
//                    .append("bsonType", "object")
//                    .append("required", List.of("title")) // 只强制要求标题字段
//                    .append("properties", new Document()
//                            .append("date", new Document()
//                                    .append("bsonType", "string")
//                                    .append("description", "日期字符串"))
//                            .append("source", new Document()
//                                    .append("bsonType", "string")
//                                    .append("description", "新闻来源"))
//                            .append("title", new Document()
//                                    .append("bsonType", "string")
//                                    .append("minLength", 3) // 降低最小长度限制
//                                    .append("description", "新闻标题"))
//                            .append("content", new Document()
//                                    .append("bsonType", "string")
//                                    .append("description", "新闻内容"))
//                            .append("url", new Document()
//                                    .append("bsonType", "string")
//                                    .append("pattern", "^https?://.*") // 简化的URL验证
//                                    .append("description", "新闻链接"))
//                    ));
//
//            db.createCollection("news",
//                    new CreateCollectionOptions().validationOptions(
//                            new ValidationOptions()
//                                    .validator(validationRules)
//                                    .validationLevel(ValidationLevel.MODERATE) // 改为MODERATE级别
//                    )
//            );
//            System.out.println("news集合创建完成");
//        }
//
//        // 打印集合统计信息
//        Document stats = db.runCommand(new Document("collStats", "news"));
//        System.out.println("news集合状态:\n" + stats.toJson());
//    }
private void initNewsCollection(MongoClient client) {
    MongoDatabase db = client.getDatabase("cypher_db");

    // 调试：打印集合状态（确认数据存在）
    Document stats = db.runCommand(new Document("collStats", "news"));
    System.out.println("news集合状态: " + stats.toJson());

    // 仅当集合不存在时创建（不再强制重建）
    if (!db.listCollectionNames().into(new ArrayList<>()).contains("news")) {
        Document validationRules = new Document("$jsonSchema", new Document()
                .append("bsonType", "object")
                .append("required", new ArrayList<>()) // 临时取消必填字段验证
                .append("properties", new Document()
                        // 保留其他字段规则...
                ));

        db.createCollection("news",
                new CreateCollectionOptions().validationOptions(
                        new ValidationOptions()
                                .validator(validationRules)
                                .validationLevel(ValidationLevel.OFF) // 关闭验证
                )
        );
    }
}
}