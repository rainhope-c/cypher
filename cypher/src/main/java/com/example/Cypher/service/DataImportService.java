package com.example.Cypher.service;

import com.example.Cypher.mongodb.NewsJsonImporter;
import com.example.Cypher.mongodb.TimelineJsonImporter;
import org.springframework.stereotype.Service;

@Service
public class DataImportService {

    private final NewsJsonImporter NewsjsonImporter;
    private final TimelineJsonImporter timelineImporter;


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
    public DataImportService(NewsJsonImporter NewsjsonImporter, TimelineJsonImporter timelineImporter) {
        this.NewsjsonImporter = NewsjsonImporter;
        this.timelineImporter = timelineImporter;
    }

    public void importNewsData(String jsonFilePath) {
        String collectionName = "news";

        NewsJsonImporter.ImportResult result = NewsjsonImporter.importJson(collectionName, jsonFilePath);

        if (result.isSuccess()) {
            System.out.println("News成功导入 " + result.getDocumentCount() + " 条数据到 " + collectionName + " 集合");
        } else {
            System.err.println("News导入失败: " + result.getError());
        }
    }
    public void importTimelineData(String jsonFilePath) {
        String collectionName = "timeline";

        TimelineJsonImporter.ImportResult result = timelineImporter.importJson(collectionName, jsonFilePath);

        if (result.isSuccess()) {
            System.out.println("timeline成功导入 " + result.getDocumentCount() + " 条数据到 " + collectionName + " 集合");
        } else {
            System.err.println("timeline导入失败: " + result.getError());
        }
    }
}