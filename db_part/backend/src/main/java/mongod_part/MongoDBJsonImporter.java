package mongod_part;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.io.File;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public class MongoDBJsonImporter {

    public static void main(String[] args) {
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "news";

        String jsonFilePath = "src/main/resources/sina20250501.json";

        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collectionName);

            File jsonFile = new File(jsonFilePath);
            System.out.println("文件绝对路径: " + jsonFile.getAbsolutePath());

            if (!jsonFile.exists()) {
                throw new RuntimeException("文件不存在: " + jsonFile.getAbsolutePath());
            }

            List<Document> documents = readJsonFile(jsonFilePath);
            if (!documents.isEmpty()) {
                List<Document> documentsWithTimestamp = addCreationTimestamp(documents);
                collection.insertMany(documentsWithTimestamp);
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

        JSONTokener tokener = new JSONTokener(fileReader);
        Object json = tokener.nextValue();

        if (json instanceof JSONObject) {
            JSONObject obj = (JSONObject) json;
            Document doc = convertIdFormat(Document.parse(obj.toString()));
            documents.add(doc);
        } else if (json instanceof JSONArray) {
            JSONArray array = (JSONArray) json;
            for (int i = 0; i < array.length(); i++) {
                Document doc = convertIdFormat(Document.parse(array.getJSONObject(i).toString()));
                documents.add(doc);
            }
        }

        fileReader.close();
        return documents;
    }

    private static Document convertIdFormat(Document original) {
        Object id = original.get("_id");
        if (id instanceof String) {
            original.put("_id", new ObjectId((String) id));
        } else if (id instanceof Document) {
            Document idDoc = (Document) id;
            if (idDoc.containsKey("$oid")) {
                original.put("_id", new ObjectId(idDoc.getString("$oid")));
            }
        }
        return original;
    }

    private static List<Document> addCreationTimestamp(List<Document> originalDocs) {
        List<Document> docsWithTimestamp = new ArrayList<>();
        Date now = new Date();

        for (Document doc : originalDocs) {
            if (!doc.containsKey("createdAt")) {
                doc.append("createdAt", now);
            }
            docsWithTimestamp.add(doc);
        }

        return docsWithTimestamp;
    }
}