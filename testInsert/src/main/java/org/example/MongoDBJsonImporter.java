import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public class MongoDBJsonImporter {

    public static void main(String[] args) {
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "test_collection";
        String jsonFilePath = "src/main/resources/sina20250501.json";

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 验证文件路径
            File jsonFile = new File(jsonFilePath);
            System.out.println("文件绝对路径: " + jsonFile.getAbsolutePath());

            if (!jsonFile.exists()) {
                throw new RuntimeException("文件不存在: " + jsonFile.getAbsolutePath());
            }

            List<Document> documents = readJsonFile(jsonFilePath);
            if (!documents.isEmpty()) {
                collection.insertMany(documents);
                System.out.println("成功插入 " + documents.size() + " 条文档");
            }
        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<Document> readJsonFile(String filePath) throws Exception {
        List<Document> documents = new ArrayList<>();
        FileReader fileReader = new FileReader(filePath);

        // 使用JSONTokener解析文件内容
        JSONTokener tokener = new JSONTokener(fileReader);
        Object json = tokener.nextValue();

        if (json instanceof JSONObject) {
            // 处理单个JSON对象
            documents.add(Document.parse(json.toString()));
        } else if (json instanceof JSONArray) {
            // 处理JSON数组
            JSONArray array = (JSONArray) json;
            for (int i = 0; i < array.length(); i++) {
                documents.add(Document.parse(array.getJSONObject(i).toString()));
            }
        }

        fileReader.close();
        return documents;
    }
}