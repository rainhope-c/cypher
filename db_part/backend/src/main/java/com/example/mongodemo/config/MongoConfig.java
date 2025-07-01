//配置数据库连接
package com.example.mongodemo.config;
import java.util.ArrayList;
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

    //建立mongo连接
    @Bean
    public MongoClient mongoClient() {
        MongoClient client = MongoClients.create("mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin");
        System.out.println("MongoDB连接成功");
        initNewsCollection(client);
        return client;
    }
    private void initNewsCollection(MongoClient client) {
        //连接到数据库cypher_db
        MongoDatabase db = client.getDatabase("cypher_db");

        // 调试：打印集合状态（确认数据存在）
        Document stats = db.runCommand(new Document("collStats", "news"));
        System.out.println("news集合状态: " + stats.toJson());

    }
}