import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCursor;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class MongoDBQueryExample {

    public static List<Document> fetchDataFromMongoDB(
            String mongoUri,
            String dbName,
            String collectionName,
            Document queryFilter  // 可自定义查询条件
    ) {
        List<Document> resultList = new ArrayList<>();

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            // 获取数据库和集合
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 执行查询
            try (MongoCursor<Document> cursor = queryFilter == null ?
                    collection.find().iterator() :
                    collection.find(queryFilter).iterator()) {

                while (cursor.hasNext()) {
                    resultList.add(cursor.next());
                }
            }

        } catch (Exception e) {
            System.err.println("Error fetching data from MongoDB: " + e.getMessage());
            e.printStackTrace();
        }

        return resultList;
    }

    public static void main(String[] args) {
        // 示例调用
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "test_collection";

        // 1. 查询所有文档
        List<Document> allData = fetchDataFromMongoDB(mongoUri, dbName, collectionName, null);
        System.out.println("All documents: " + allData);

        // 2. 带条件查询（例如 age > 25）
        Document queryFilter = new Document("age", new Document("$gt", 25));
        List<Document> filteredData = fetchDataFromMongoDB(mongoUri, dbName, collectionName, queryFilter);
        System.out.println("Filtered documents: " + filteredData);
    }
}