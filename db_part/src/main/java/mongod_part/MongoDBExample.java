package mongod_part;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

public class MongoDBExample {

    public static void main(String[] args) {
        // MongoDB 连接信息
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "test_collection";

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            // 获取数据库
            MongoDatabase database = mongoClient.getDatabase(dbName);

            // 获取集合（如果不存在会自动创建）
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 创建要插入的文档
            Document document = new Document()
                    .append("name", "John Doe")
                    .append("age", 30)
                    .append("email", "john.doe@example.com")
                    .append("address", new Document()
                            .append("street", "123 Main St")
                            .append("city", "New York")
                            .append("zip", "10001"));

            // 插入单个文档
            collection.insertOne(document);
            System.out.println("文档插入成功！");

            // 查询并打印插入的文档
            System.out.println("插入的文档：");
            for (Document doc : collection.find()) {
                System.out.println(doc.toJson());
            }

        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}