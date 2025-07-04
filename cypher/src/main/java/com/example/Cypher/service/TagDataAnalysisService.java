package com.example.Cypher.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.aggregations.StringTermsAggregate;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.example.Cypher.model.News;
import com.example.Cypher.util.NewsConverter;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;


@Service
public class TagDataAnalysisService {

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
    SearchRequest request;

    // 判断是否为“全部”，决定是否加上tag筛选
    if ("全部".equals(tag)) {
        // 不加任何筛选条件
        request = SearchRequest.of(s -> s
                .index("news")
                .size(0)
                .query(q -> q.matchAll(m -> m))  // 查询全部
                .aggregations("sentiment_distribution", a -> a
                        .terms(t -> t
                                .field("sentiment.keyword")
                                .size(3)
                        )
                )
        );
    } else {
        // 加上tag筛选条件
        request = SearchRequest.of(s -> s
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
    }

    long startTime = System.currentTimeMillis();
    SearchResponse<Void> response = client.search(request, Void.class);
    long endTime = System.currentTimeMillis();

    StringTermsAggregate sentimentAgg = response.aggregations()
            .get("sentiment_distribution")
            .sterms();

    Map<String, Long> result = sentimentAgg.buckets().array()
            .stream()
            .collect(Collectors.toMap(
                    b -> b.key().stringValue(),
                    b -> b.docCount()
            ));

    return result;
}

    public Map<String, Long> getKeywordStatsByTag(String tag) throws IOException {
        // 构建查询请求
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .size(0)
                .query(q -> q
                        .term(t -> t
                                .field("tag.keyword")
                                .value(tag)
                        )
                )
                .aggregations("keywords_stats", a -> a
                        .terms(t -> t
                                .field("keywords.keyword")
                                .size(10000)
                        )
                )
        );

        // 执行查询
        SearchResponse<Void> response = client.search(request, Void.class);

        // 处理聚合结果
        StringTermsAggregate keywordsAgg = response.aggregations()
                .get("keywords_stats")
                .sterms();

        // 构建返回结果
        return keywordsAgg.buckets().array()
                .stream()
                .collect(Collectors.toMap(
                        b -> b.key().stringValue(),
                        b -> b.docCount()
                ));
    }


    public long getTodayDocumentCountByTag(String tag) throws IOException {
        // 获取当前日期
        LocalDate today = LocalDate.now();

        // 将日期格式化为"xx月xx日"的格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM月dd日");
        String formattedDate = today.format(formatter);

        // 调用提供的方法
        return getDocumentCountByTagAndTime(tag, formattedDate);
    }
    public long getDocumentCountByTagAndTime(String tag, String time) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .size(0)
                .trackTotalHits(t -> t.enabled(true))
                .query(q -> q
                        .bool(b -> b
                                .must(m -> m
                                        .term(t -> t
                                                .field("tag.keyword")
                                                .value(tag)
                                        )
                                )
                                .must(m -> m
                                        .matchPhrase(mp -> mp
                                                .field("time")
                                                .query(time)
                                        )
                                )
                        )
                )
        );

        SearchResponse<Void> response = client.search(request, Void.class);
        return response.hits().total().value();
    }
    // 获取过去7天每天的文档数量（包括今天）
    public Map<String, Long> getDocumentCountLast7DaysByTag(String tag) throws IOException {
        Map<String, Long> result = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM月dd日");

        for (int i = 0; i < 7; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            String formattedDate = date.format(formatter);
            long count = getDocumentCountByTagAndTime(tag, formattedDate);
            result.put(formattedDate, count);
        }

        return result;
    }

}