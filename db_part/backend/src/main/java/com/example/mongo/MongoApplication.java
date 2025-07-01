package com.example.mongo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories(basePackages = "com.example.mongo.repository")
@ComponentScan(basePackages = {
        "com.example",
//        "com.example.shared.components"  // 如果有共享组件
})
public class MongoApplication {
    // 使用条件启动（通过profile控制）
    public static void main(String[] args) {
        SpringApplication.run(MongoApplication.class, args);
    }
}