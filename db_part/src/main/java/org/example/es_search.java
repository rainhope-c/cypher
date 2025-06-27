import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClients;
import org.apache.http.impl.nio.client.CloseableHttpAsyncClient;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.impl.client.HttpClients;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Map;

public class es_search {

    public static ElasticsearchClient createSecureClient() throws IOException, GeneralSecurityException {
        // 替换为你的实际用户名密码
        String hostname = "8.148.74.44";
        int port = 9200;
        String username = "elastic";
        String password = "vS-f449_ukiyJ2e9A7if";  // 替换为实际密码

        // 配置身份验证
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY,
                new UsernamePasswordCredentials(username, password));

        // 忽略 SSL 证书校验（用于测试，正式部署建议配置 CA）
        SSLContext sslContext = SSLContextBuilder.create()
                .loadTrustMaterial(null, (certificate, authType) -> true)
                .build();

        RestClientBuilder builder = RestClient.builder(
                        new org.apache.http.HttpHost(hostname, port, "https"))
                .setHttpClientConfigCallback(httpClientBuilder -> httpClientBuilder
                        .setDefaultCredentialsProvider(credentialsProvider)
                        .setSSLContext(sslContext)
                        .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                );

        RestClient restClient = builder.build();

        // 构造客户端
        return new ElasticsearchClient(new RestClientTransport(restClient, new JacksonJsonpMapper()));
    }

    public static void main(String[] args) throws Exception {
        ElasticsearchClient client = createSecureClient();

        // 测试一个简单搜索
        SearchRequest request = SearchRequest.of(s -> s
                .index("news_articles")
                .query(q -> q
                        .match(m -> m
                                .field("title")
                                .query("矿产协议")
                        )
                )
        );

        SearchResponse<Map> response = client.search(request, Map.class);
        response.hits().hits().forEach(hit -> {
//            System.out.println("得分: " + hit.score());
            System.out.println("内容: " + hit.source());
        });
    }
}
