package com.example.mongodemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
// 如果Controller在不同包，需添加扫描路径
@EnableMongoRepositories(basePackages = "com.example.repository")
@ComponentScan(basePackages = "com.example")
public class MongodemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(MongodemoApplication.class, args);
    }
}