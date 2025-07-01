package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import({
        com.example.mongo.MongoApplication.class,
        com.example.elastic.ElasticApplication.class
})
public class MainApplication {
    public static void main(String[] args) {
        //单独运行mongo
//        SpringApplication.run(MongoApplication.class, args);
        SpringApplication.run(MainApplication.class, args);
    }
}