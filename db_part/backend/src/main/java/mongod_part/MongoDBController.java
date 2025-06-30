package mongod_part;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/mongo")
public class MongoDBController {

    @PostMapping("/import")
    public ResponseEntity<String> importJsonToMongoDB(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin") String mongoUri,
            @RequestParam(required = false, defaultValue = "cypher_db") String dbName,
            @RequestParam(required = false, defaultValue = "news") String collectionName) {

        try {
            // 保存上传的文件到临时目录
            File tempFile = File.createTempFile("upload-", ".json");
            try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                fos.write(file.getBytes());
            }

            // 使用你原来的导入逻辑
            try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
                MongoDatabase database = mongoClient.getDatabase(dbName);
                MongoCollection<Document> collection = database.getCollection(collectionName);

                List<Document> documents = readJsonFile(tempFile.getAbsolutePath());
                if (!documents.isEmpty()) {
                    List<Document> documentsWithTimestamp = addCreationTimestamp(documents);
                    collection.insertMany(documentsWithTimestamp);
                    return ResponseEntity.ok("成功插入 " + documents.size() + " 条文档");
                }
                return ResponseEntity.ok("没有数据可插入");
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("导入失败: " + e.getMessage());
        }
    }

    private List<Document> readJsonFile(String filePath) throws Exception {
        // 这里使用你原来的 readJsonFile 方法实现
        // 为了简洁省略具体实现，实际项目中应该包含这部分代码
        return new ArrayList<>();
    }

    private List<Document> addCreationTimestamp(List<Document> originalDocs) {
        // 这里使用你原来的 addCreationTimestamp 方法实现
        return originalDocs;
    }
}