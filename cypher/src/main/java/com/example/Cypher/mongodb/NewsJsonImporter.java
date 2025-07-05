package com.example.Cypher.mongodb;

import com.mongodb.MongoBulkWriteException;
import com.mongodb.bulk.BulkWriteError;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.InsertManyOptions;
import org.bson.Document;
import org.springframework.stereotype.Component;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

@Component
public class NewsJsonImporter {

    private final MongoClient mongoClient;

    // 通过构造函数注入MongoClient
    public NewsJsonImporter(MongoClient mongoClient) {
        this.mongoClient = mongoClient;
    }

    public ImportResult importJson(String collectionName, String jsonFilePath) {
        ImportResult result = new ImportResult();

        try {
            MongoDatabase database = mongoClient.getDatabase("cypher_db");
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 验证文件路径
            File jsonFile = new File(jsonFilePath);
            result.setFilePath(jsonFile.getAbsolutePath());

            if (!jsonFile.exists()) {
                throw new RuntimeException("文件不存在: " + jsonFile.getAbsolutePath());
            }

            List<Document> documents = readJsonFile(jsonFilePath);
            if (!documents.isEmpty()) {
                InsertManyOptions options = new InsertManyOptions().ordered(false);
                try {
                    collection.insertMany(documents, options);
                    result.setSuccess(true);
                    result.setDocumentCount(documents.size());
                } catch (MongoBulkWriteException e) {
                    int successCount = documents.size() - e.getWriteErrors().size();
                    result.setSuccess(true); // 部分成功，也算导入成功
                    result.setDocumentCount(successCount);

                    // 输出重复的文档信息
                    for (BulkWriteError error : e.getWriteErrors()) {
                        if (error.getCode() == 11000) {
                            int dupIndex = error.getIndex();
                            String dupTitle = (dupIndex >= 0 && dupIndex < documents.size())
                                    ? documents.get(dupIndex).getString("title")
                                    : "未知标题";
                            System.out.println("跳过重复标题: " + dupTitle);
                        } else {
                            System.err.println("非重复错误: " + error);
                            result.setSuccess(false);
                            result.setError(error.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError(e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    private List<Document> readJsonFile(String filePath) throws Exception {
        List<Document> documents = new ArrayList<>();
        try (FileReader fileReader = new FileReader(filePath)) {
            JSONTokener tokener = new JSONTokener(fileReader);
            Object json = tokener.nextValue();

            if (json instanceof JSONObject) {
                documents.add(Document.parse(json.toString()));
            } else if (json instanceof JSONArray) {
                JSONArray array = (JSONArray) json;
                for (int i = 0; i < array.length(); i++) {
                    documents.add(Document.parse(array.getJSONObject(i).toString()));
                }
            }
        }
        return documents;
    }

    // 结果封装类
    public static class ImportResult {
        private boolean success;
        private int documentCount;
        private String filePath;
        private String error;

        // getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public int getDocumentCount() { return documentCount; }
        public void setDocumentCount(int documentCount) { this.documentCount = documentCount; }
        public String getFilePath() { return filePath; }
        public void setFilePath(String filePath) { this.filePath = filePath; }
        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}