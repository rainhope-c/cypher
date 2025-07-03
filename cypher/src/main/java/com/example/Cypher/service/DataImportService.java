package com.example.Cypher.service;

import com.example.Cypher.config.MongoConfig;
import com.example.Cypher.mongodb.MongoDBJsonImporter;
import com.mongodb.client.MongoClient;
import org.springframework.stereotype.Service;

@Service
public class DataImportService {

    private final MongoDBJsonImporter jsonImporter;


    //使用方法
    // 手动创建MongoClient
//    MongoConfig mongoConfig = new MongoConfig();
//    MongoClient mongoClient = mongoConfig.mongoClient();
//    // 创建依赖组件
//    MongoDBJsonImporter importer = new MongoDBJsonImporter(mongoClient);
//    DataImportService importService = new DataImportService(importer);
//    // 测试文件路径
//    String jsonFilePath = "cypher/src/main/resources/out/testjson.json"; // 或绝对路径
//    importService.importNewsData(jsonFilePath);
    public DataImportService(MongoDBJsonImporter jsonImporter) {
        this.jsonImporter = jsonImporter;
    }

    public void importNewsData(String jsonFilePath) {
        String collectionName = "news";

        MongoDBJsonImporter.ImportResult result = jsonImporter.importJson(collectionName, jsonFilePath);

        if (result.isSuccess()) {
            System.out.println("成功导入 " + result.getDocumentCount() + " 条数据到 " + collectionName + " 集合");
        } else {
            System.err.println("导入失败: " + result.getError());
        }
    }
}