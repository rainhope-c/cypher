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
    /**
     * 导入时间线数据到MongoDB（自动跳过重复title的文档）
     * @param jsonFilePath JSON文件路径（支持单个对象或数组格式）
     */
    public void importTimelineData(String jsonFilePath) {
        final String collectionName = "timeline";

        // 1. 执行导入
        TimelineJsonImporter.ImportResult result = timelineImporter.importJson(collectionName, jsonFilePath);

        // 2. 处理导入结果
        if (result.isSuccess()) {
            String msg = String.format(
                    "✅ 时间线数据导入成功\n" +
                            "───────────────────────\n" +
                            "文件路径: %s\n" +
                            "导入集合: %s\n" +
                            "成功导入: %d 条数据\n" +
                            "跳过重复: %s\n" +
                            "───────────────────────",
                    result.getFilePath(),
                    collectionName,
                    result.getDocumentCount(),
                    result.getError() != null ? result.getError() : "0 条"
            );
            System.out.println(msg);
        } else {
            String errMsg = String.format(
                    "❌ 时间线导入失败\n" +
                            "───────────────────────\n" +
                            "文件路径: %s\n" +
                            "错误原因: %s\n" +
                            "───────────────────────",
                    result.getFilePath(),
                    result.getError()
            );
            System.err.println(errMsg);
        }
    }
}