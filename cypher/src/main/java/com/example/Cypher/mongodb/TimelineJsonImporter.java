package com.example.Cypher.mongodb;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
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
public class TimelineJsonImporter {

    private final MongoClient mongoClient;

    // 通过构造函数注入MongoClient
    public TimelineJsonImporter(MongoClient mongoClient) {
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

            List<Document> documents = readAndConvertJsonFile(jsonFilePath);
            if (!documents.isEmpty()) {
                collection.insertMany(documents);
                result.setSuccess(true);
                result.setDocumentCount(documents.size());
            }
        } catch (Exception e) {
            result.setSuccess(false);
            result.setError(e.getMessage());
            e.printStackTrace();
        }

        return result;
    }

    private List<Document> readAndConvertJsonFile(String filePath) throws Exception {
        List<Document> documents = new ArrayList<>();
        try (FileReader fileReader = new FileReader(filePath)) {
            JSONTokener tokener = new JSONTokener(fileReader);
            Object json = tokener.nextValue();

            if (json instanceof JSONObject) {
                // 处理单个JSON对象
                documents.add(convertTimelineDocument((JSONObject) json));
            } else if (json instanceof JSONArray) {
                // 处理JSON数组
                JSONArray array = (JSONArray) json;
                for (int i = 0; i < array.length(); i++) {
                    documents.add(convertTimelineDocument(array.getJSONObject(i)));
                }
            }
        }
        return documents;
    }

    /**
     * 将JSONObject转换为MongoDB Document，确保符合timeline数据结构
     */
    private Document convertTimelineDocument(JSONObject jsonObject) {
        Document document = new Document();

        // 处理_id字段
        if (jsonObject.has("_id")) {
            document.put("_id", jsonObject.getString("_id"));
        }

        // 处理title字段
        document.put("title", jsonObject.getString("title"));

        // 处理events数组
        JSONArray eventsArray = jsonObject.getJSONArray("events");
        List<Document> events = new ArrayList<>();

        for (int i = 0; i < eventsArray.length(); i++) {
            JSONObject eventObj = eventsArray.getJSONObject(i);
            Document eventDoc = new Document();
            eventDoc.put("stage", eventObj.getString("stage"));
            eventDoc.put("summary", eventObj.getString("summary"));
            eventDoc.put("time", eventObj.getString("time"));
            events.add(eventDoc);
        }

        document.put("events", events);
        return document;
    }

    // 结果封装类（与NewsJsonImporter相同）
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