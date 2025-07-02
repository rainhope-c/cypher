package org.example;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;

public class SimpleNewsInserter {

    /**
     * 向MongoDB插入新闻文档（无重复检查）
     * @param mongoUri MongoDB连接字符串
     * @param dbName 数据库名称
     * @param collectionName 集合名称
     * @param newsData 新闻数据文档
     * @return 插入成功的文档ID
     */
    public static String insertNews(String mongoUri,
                                    String dbName,
                                    String collectionName,
                                    Document newsData) {
        try (MongoClient mongoClient = MongoClients.create(mongoUri)) {
            MongoDatabase database = mongoClient.getDatabase(dbName);
            MongoCollection<Document> collection = database.getCollection(collectionName);

            // 自动添加_id和创建时间（如果不存在）
            if (!newsData.containsKey("_id")) {
                newsData.append("_id", new ObjectId());
            }
            newsData.append("create_time", new Date());

            // 执行插入
            collection.insertOne(newsData);
            System.out.println("新闻插入成功，ID: " + newsData.get("_id"));
            return newsData.get("_id").toString();

        } catch (Exception e) {
            System.err.println("插入新闻失败: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    // 使用示例
    public static void main(String[] args) {
        String mongoUri = "mongodb://admin:123456@8.148.74.44:27017/admin?authSource=admin";
        String dbName = "cypher_db";
        String collectionName = "news";

        // 构建新闻文档
        Document news = new Document()
                .append("title", "中国新能源企速海外建厂 互利共赢提升供应链韧性")
                .append("url", "https://www.nanewscn/cj/2025/06-29/10439919.shtml")
                .append("time", "2025年06月29日13:03")
                .append("from", "中国新闻网")
                .append("summary", "中国新能源企业赴海外建厂，给当地带去就业机会，互利共赢提升供应链韧性。")
                .append("keywords", List.of("新能源", "海外建厂", "供应链"))
                .append("sentiment", "正面")
                .append("tag", "财经")
                .append("event_analysis", "中国新能源企业加速海外建厂...");


        // 执行插入
        String id = insertNews(mongoUri, dbName, collectionName, news);
        if (id != null) {
            System.out.println("成功插入，文档ID: " + id);
        }
    }
}