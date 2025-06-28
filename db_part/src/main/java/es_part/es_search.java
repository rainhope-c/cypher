//实现了按照title content和source进行搜索

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.ssl.SSLContextBuilder;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import co.elastic.clients.json.JsonData;

import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Map;

public class es_search {

    public static ElasticsearchClient createSecureClient() throws IOException, GeneralSecurityException {
        String hostname = "8.148.74.44";
        int port = 9200;
        String username = "elastic";
        String password = "vS-f449_ukiyJ2e9A7if";

        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY,
                new UsernamePasswordCredentials(username, password));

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
        return new ElasticsearchClient(new RestClientTransport(restClient, new JacksonJsonpMapper()));
    }

    public static void searchByTitle(ElasticsearchClient client, String title) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .query(q -> q.match(m -> m.field("title").query(title)))
        );
        printResults(client, request);
    }

    public static void searchByContent(ElasticsearchClient client, String content) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .query(q -> q.match(m -> m.field("content").query(content)))
        );
        printResults(client, request);
    }

    public static void searchBySource(ElasticsearchClient client, String source) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .query(q -> q.term(t -> t.field("source.keyword").value(source)))
        );
        printResults(client, request);
    }

    public static void printResults(ElasticsearchClient client, SearchRequest request) throws IOException {
        SearchResponse<Map> response = client.search(request, Map.class);
        response.hits().hits().forEach(hit -> {
            System.out.println("结果: " + hit.source());
        });
    }

    public static void main(String[] args) throws Exception {
        ElasticsearchClient client = createSecureClient();

        searchByTitle(client, "美国");
        searchByContent(client, "石油");
        searchBySource(client, "央视");
    }
}
