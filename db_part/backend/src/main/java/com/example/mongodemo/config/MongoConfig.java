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