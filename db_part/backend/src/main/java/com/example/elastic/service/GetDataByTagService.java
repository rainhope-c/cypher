package com.example.elastic.service;

//import co.elastic.clients.elasticsearch._types.aggregations.TermsAggregationOrder;
import java.util.List;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.example.elastic.util.NewsConverter;
import com.example.model.News;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GetDataByTagService {

    @Autowired
    private ElasticsearchClient client;

    public List<News> searchByTag(String tag) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .query(q -> q.match(m -> m.field("tag").query(tag)))
        );

        SearchResponse<Map> response = client.search(request, Map.class);

        return response.hits().hits().stream()
                .map(hit -> {
                    Map<String, Object> source = hit.source();
                    News news = NewsConverter.fromMap(source);
                    // 如果需要保留Elasticsearch的文档ID
                    if (hit.id() != null) {
                        news.setId(new ObjectId(hit.id()));
                    }
                    return news;
                })
                .collect(Collectors.toList());
    }
//
public Map<String, Long> getSentimentStatsByTag(String tag) throws IOException {
    // 打印输入参数
    System.out.println("=== 开始执行 getSentimentStatsByTag ===");
    System.out.println("输入参数 tag: " + tag);

    // 1. 构建查询请求
    System.out.println("\n1. 构建查询请求...");
    SearchRequest request = SearchRequest.of(s -> s
            .index("news")
            .size(0)
            .query(q -> q
                    .bool(b -> b
                            .must(m -> m
                                    .term(t -> t
                                            .field("tag.keyword")
                                            .value(tag)
                                    )
                            )
                    )
            )
            .aggregations("sentiment_distribution", a -> a
                    .terms(t -> t
                            .field("sentiment.keyword")
                            .size(3)
                    )
            )
    );

    // 打印构建的请求
    System.out.println("构建的查询请求: ");
    System.out.println(request.toString());
    System.out.println("请求构建完成");

    // 2. 执行查询
    System.out.println("\n2. 执行查询...");
    long startTime = System.currentTimeMillis();
    SearchResponse<Void> response = client.search(request, Void.class);
    long endTime = System.currentTimeMillis();

    // 打印查询结果基本信息
    System.out.println("查询完成，耗时: " + (endTime - startTime) + "ms");
    System.out.println("总命中数: " + response.hits().total().value());
    System.out.println("是否超时: " + response.timedOut());

    // 3. 处理聚合结果
    System.out.println("\n3. 处理聚合结果...");
    if (response.aggregations() == null) {
        System.out.println("警告: 聚合结果为空");
    }

    StringTermsAggregate sentimentAgg = response.aggregations()
            .get("sentiment_distribution")
            .sterms();

    if (sentimentAgg == null) {
        System.out.println("警告: sentiment_distribution 聚合结果为空");
    }

    // 打印聚合结果详情
    System.out.println("聚合 buckets 数量: " + sentimentAgg.buckets().array().size());
    System.out.println("聚合结果详情:");
    sentimentAgg.buckets().array().forEach(bucket -> {
        System.out.println("- " + bucket.key().stringValue() + ": " + bucket.docCount());
    });

    // 构建返回结果
    Map<String, Long> result = sentimentAgg.buckets().array()
            .stream()
            .collect(Collectors.toMap(
                    b -> b.key().stringValue(),
                    b -> b.docCount()
            ));

    // 打印最终返回结果
    System.out.println("\n最终返回结果:");
    System.out.println(result);
    System.out.println("=== 方法执行结束 ===");

    return result;
}
}