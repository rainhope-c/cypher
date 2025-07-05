package com.example.Cypher.mongodb;

import com.mongodb.MongoBulkWriteException;
import com.mongodb.bulk.BulkWriteResult;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class TimelineJsonImporter {

    private final MongoClient mongoClient;

    public TimelineJsonImporter(MongoClient mongoClient) {
        this.mongoClient = mongoClient;
    }

    public ImportResult importJson(String collectionName, String jsonFilePath) {
        ImportResult result = new ImportResult();
        result.setFilePath(new File(jsonFilePath).getAbsolutePath());

        try {
            MongoDatabase database = mongoClient.getDatabase("cypher_db");
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 1. 读取并转换JSON文件
            List<Document> documents = readAndConvertJsonFile(jsonFilePath);
            if (documents.isEmpty()) {
                result.setSuccess(true);
                result.setDocumentCount(0);
                return result;
            }

            // 2. 获取已存在的title集合
            Set<String> existingTitles = getExistingTitles(collection);

            // 3. 过滤掉title已存在的文档
            List<Document> filteredDocuments = filterExistingTitles(documents, existingTitles);

            if (filteredDocuments.isEmpty()) {
                result.setSuccess(true);
                result.setDocumentCount(0);
                result.setError("所有数据已存在（title重复），跳过导入");
                return result;
            }

            // 4. 配置批量插入选项（不按顺序插入 + 跳过错误）
            InsertManyOptions options = new InsertManyOptions().ordered(false);

            // 5. 执行批量插入
            collection.insertMany(filteredDocuments, options);

            // 6. 全部成功的情况
            result.setSuccess(true);
            result.setDocumentCount(filteredDocuments.size());
            result.setError(String.format(
                    "导入成功（%d条），跳过%d条title重复数据",
                    filteredDocuments.size(), documents.size() - filteredDocuments.size()
            ));

        } catch (MongoBulkWriteException e) {
            // 7. 处理批量插入中的重复错误
            BulkWriteResult writeResult = e.getWriteResult();
            int insertedCount = writeResult.getInsertedCount();
            int duplicateCount = e.getWriteErrors().size();

            result.setSuccess(true); // 部分成功仍视为成功
            result.setDocumentCount(insertedCount);
            result.setError(String.format(
                    "部分数据导入成功（%d条），跳过%d条重复数据",
                    insertedCount, duplicateCount
            ));

        } catch (Exception e) {
            // 8. 其他错误处理
            result.setSuccess(false);
            result.setError("导入失败: " + e.getMessage());
        }

        return result;
    }

    private Set<String> getExistingTitles(MongoCollection<Document> collection) {
        Set<String> titles = new HashSet<>();
        // 只查询title字段，减少数据传输量
        collection.find().projection(new Document("title", 1))
                .forEach(doc -> titles.add(doc.getString("title")));
        return titles;
    }

    private List<Document> filterExistingTitles(List<Document> documents, Set<String> existingTitles) {
        List<Document> filtered = new ArrayList<>();
        for (Document doc : documents) {
            String title = doc.getString("title");
            if (!existingTitles.contains(title)) {
                filtered.add(doc);
                existingTitles.add(title); // 防止同一批数据中的重复title
            }
        }
        return filtered;
    }

    private List<Document> readAndConvertJsonFile(String filePath) throws Exception {
        List<Document> documents = new ArrayList<>();
        try (FileReader fileReader = new FileReader(filePath)) {
            JSONTokener tokener = new JSONTokener(fileReader);
            Object json = tokener.nextValue();

            if (json instanceof JSONObject) {
                documents.add(convertTimelineDocument((JSONObject) json));
            } else if (json instanceof JSONArray) {
                JSONArray array = (JSONArray) json;
                for (int i = 0; i < array.length(); i++) {
                    documents.add(convertTimelineDocument(array.getJSONObject(i)));
                }
            }
        }
        return documents;
    }

    private Document convertTimelineDocument(JSONObject jsonObject) {
        Document document = new Document();

        // 1. 处理ID（如果未提供则后续由MongoDB自动生成）
        if (jsonObject.has("_id")) {
            document.put("_id", jsonObject.getString("_id"));
        }

        // 2. 必填字段处理
        document.put("title", jsonObject.getString("title"));

        // 3. 添加时间戳（如果原始数据没有）
        if (!jsonObject.has("create_time")) {
            document.put("create_time", new java.util.Date());
        }

        // 4. 处理events数组
        JSONArray eventsArray = jsonObject.getJSONArray("events");
        List<Document> events = new ArrayList<>();

        for (int i = 0; i < eventsArray.length(); i++) {
            JSONObject eventObj = eventsArray.getJSONObject(i);
            Document eventDoc = new Document()
                    .append("stage", eventObj.getString("stage"))
                    .append("summary", eventObj.getString("summary"))
                    .append("time", eventObj.getString("time"));
            events.add(eventDoc);
        }

        document.put("events", events);
        return document;
    }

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

        @Override
        public String toString() {
            return String.format(
                    "ImportResult{success=%s, count=%d, file='%s', error='%s'}",
                    success, documentCount, filePath, error != null ? error : "null"
            );
        }
    }
}