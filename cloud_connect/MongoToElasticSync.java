import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Result;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.mongodb.client.MongoChangeStreamCursor;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import com.mongodb.client.model.changestream.FullDocument;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.apache.http.message.BasicHeader;
import org.apache.http.nio.conn.ssl.SSLIOSessionStrategy;
import org.apache.http.ssl.SSLContexts;
import org.bson.Document;
import org.elasticsearch.client.RestClient;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import com.mongodb.client.model.changestream.OperationType;
import org.bson.BsonDocument;
import org.bson.BsonValue;


import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Map;

public class MongoToElasticSync implements AutoCloseable {

    private final ElasticsearchClient esClient;
    private final RestClient restClient;
    private final ElasticsearchTransport transport;

    public MongoToElasticSync() throws Exception {
        // ES服务器地址和端口（注意改成https）
        String hostname = "localhost";
        int port = 9200;
        String scheme = "https"; // 使用 https

        // ES账号密码，注意替换成你自己的用户名和密码
        final String username = "elastic";
        final String password = "vS-f449_ukiyJ2e9A7if";

        // 设置认证信息
        CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
                new AuthScope(hostname, port),
                new UsernamePasswordCredentials(username, password)
        );

        // 创建忽略证书验证的SSLContext（测试环境用，生产环境应使用有效证书）
        SSLContext sslContext = createIgnoreVerifySSL();

        // 构建 RestClient，使用 https + 认证 + 忽略证书校验
        this.restClient = RestClient.builder(new HttpHost(hostname, port, scheme))
                .setHttpClientConfigCallback(httpClientBuilder ->
                        httpClientBuilder
                                .setSSLContext(sslContext)
                                .setDefaultCredentialsProvider(credentialsProvider)
                                .setSSLStrategy(new SSLIOSessionStrategy(sslContext))
                )
                // 也可以在这里添加默认请求头，例如 Content-Type 等
                .build();

        // 创建 ElasticsearchTransport 以便配合 Elasticsearch Java 客户端
        this.transport = new RestClientTransport(restClient, new JacksonJsonpMapper());

        // 创建 Elasticsearch 客户端实例
        this.esClient = new ElasticsearchClient(transport);
    }

    /**
     * 监听 MongoDB 指定数据库和集合的变更流，实时同步变更到 Elasticsearch
     *
     * @param mongoUri MongoDB 连接字符串
     * @param dbName   数据库名
     * @param collectionName 集合名（也是 Elasticsearch 索引名）
     */
    public void sync(String mongoUri, String dbName, String collectionName) {
        try (var mongoClient = MongoClients.create(mongoUri)) {
            MongoCollection<Document> collection = mongoClient.getDatabase(dbName)
                    .getCollection(collectionName);

            MongoChangeStreamCursor<ChangeStreamDocument<Document>> cursor = collection.watch()
                    .fullDocument(FullDocument.UPDATE_LOOKUP)
                    .cursor();

            System.out.println("开始监听 MongoDB Change Stream...");

            while (cursor.hasNext()) {
                ChangeStreamDocument<Document> change = cursor.next();

                // 处理删除操作
                if (change.getOperationType() == OperationType.DELETE) {
                    handleDeleteOperation(change, collectionName);
                    continue;
                }

                // 处理插入和更新操作
                Document fullDoc = change.getFullDocument();
                if (fullDoc == null) {
                    System.out.println("无完整文档，跳过...");
                    continue;
                }

                String docId = processDocumentId(fullDoc);
                fullDoc.remove("_id");

                try {
                    Map<String, Object> docMap = fullDoc.entrySet().stream()
                            .collect(java.util.stream.Collectors.toMap(
                                    Map.Entry::getKey,
                                    Map.Entry::getValue
                            ));

                    IndexResponse response = esClient.index(i -> i
                            .index(collectionName)
                            .id(docId)
                            .document(docMap)
                    );

                    System.out.println("同步成功，操作类型: " + change.getOperationType() +
                            ", 文档ID: " + docId);
                } catch (IOException e) {
                    System.err.println("Elasticsearch 索引失败: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("MongoDB 操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    // 处理删除操作
    private void handleDeleteOperation(ChangeStreamDocument<Document> change, String indexName) {
        try {
            // 获取被删除文档的ID
            BsonDocument documentKey = change.getDocumentKey();
            BsonValue idValue = documentKey.get("_id");

            String docId;
            if (idValue.isObjectId()) {
                // 直接处理ObjectId情况
                docId = idValue.asObjectId().getValue().toString();
            } else if (idValue.isDocument()) {
                // 处理嵌套文档情况（如 {"_id": {"$oid": "..."}}）
                docId = idValue.asDocument().getObjectId("$oid").getValue().toString();
            } else {
                // 其他类型转为字符串
                docId = idValue.toString();
            }

            // 从Elasticsearch中删除对应文档
            DeleteResponse response = esClient.delete(d -> d
                    .index(indexName)
                    .id(docId)
            );

            System.out.println("删除同步成功，文档ID: " + docId +
                    ", 结果: " + response.result());
        } catch (Exception e) {
            System.err.println("同步删除操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 处理文档ID
    private String processDocumentId(Document doc) {
        Object idValue = doc.get("_id");
        if (idValue instanceof org.bson.types.ObjectId) {
            return ((org.bson.types.ObjectId) idValue).toHexString();
        }
        return idValue.toString();
    }

    /**
     * 创建一个忽略所有证书验证的SSLContext（方便测试环境连接https）
     * 生产环境请使用合法证书，去掉此方法和相关配置
     */
    private static SSLContext createIgnoreVerifySSL() throws Exception {
        SSLContext sc = SSLContexts.custom().build();
        sc.init(null, new TrustManager[]{
                new X509TrustManager() {
                    @Override public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                    @Override public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                    @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                }
        }, new SecureRandom());
        return sc;
    }

    /**
     * 关闭 Elasticsearch 客户端资源
     */
    @Override
    public void close() {
        try {
            if (transport != null) transport.close();
            if (restClient != null) restClient.close();
        } catch (IOException e) {
            System.err.println("关闭 Elasticsearch 客户端时出错: " + e.getMessage());
        }
    }

    /**
     * 主函数，示例调用
     */
    public static void main(String[] args) {
        try (MongoToElasticSync sync = new MongoToElasticSync()) {
            // 使用认证信息连接
            String mongoUri = "mongodb://admin:123456@localhost:27017/admin?authSource=admin";
            String dbName = "cypher_db";
            String collectionName = "news";

            sync.sync(mongoUri, dbName, collectionName);
        } catch (Exception e) {
            System.err.println("同步服务启动失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}