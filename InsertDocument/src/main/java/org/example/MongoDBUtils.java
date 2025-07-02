package org.example;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.InsertManyOptions;
import com.mongodb.MongoBulkWriteException;
import org.bson.Document;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public class MongoDBUtils {

    //在项目中的MongoConfig中已经完成了对数据库的连接 所有在合并的时候需要吧这部分简化一下
    public static int importJsonToMongoDB(String mongoUri,
                                          String dbName,
                                          String collectionName,
                                          String jsonFilePath,
                                          boolean skipDuplicates) {
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 验证文件存在性
            File jsonFile = new File(jsonFilePath);
            if (!jsonFile.exists()) {
                throw new RuntimeException("JSON文件不存在: " + jsonFile.getAbsolutePath());
            }

            // 读取并解析JSON文件
            List<Document> documents = readJsonFile(jsonFilePath);
            if (documents.isEmpty()) {
                System.out.println("警告: JSON文件未包含有效数据");
                return 0;
            }

            // 执行插入操作
            try {
                if (skipDuplicates) {
                    InsertManyOptions options = new InsertManyOptions().ordered(false);
                    collection.insertMany(documents, options);
                    System.out.println("成功插入 " + documents.size() + " 条文档(已跳过重复文档)");
                    return documents.size();
                } else {
                    collection.insertMany(documents);
                    System.out.println("成功插入 " + documents.size() + " 条文档");
                    return documents.size();
                }
            } catch (MongoBulkWriteException e) {
                int insertedCount = documents.size() - e.getWriteErrors().size();
                System.out.println("部分文档插入成功: " + insertedCount + " 条, 跳过 " +
                        e.getWriteErrors().size() + " 条重复文档");
                return insertedCount;
            }
        } catch (Exception e) {
            throw new RuntimeException("MongoDB导入失败: " + e.getMessage(), e);
        }
    }

    private static List<Document> readJsonFile(String filePath) throws Exception {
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

    // 使用示例
    public static void main(String[] args) {
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "news";
        String jsonFilePath = "src/main/resources/测试文档.json";

        try {
            int insertedCount = importJsonToMongoDB(
                    mongoUri,
                    dbName,
                    collectionName,
                    jsonFilePath,
                    true  // 跳过重复文档
            );
            System.out.println("实际插入数量: " + insertedCount);
        } catch (Exception e) {
            System.err.println("导入失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}