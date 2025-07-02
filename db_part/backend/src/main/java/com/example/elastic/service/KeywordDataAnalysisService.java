package com.example.elastic.service;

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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KeywordDataAnalysisService {

    @Autowired
    private ElasticsearchClient client;

    public List<News> searchByKeyword(String keyword) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .query(q -> q.match(m -> m.field("keywords").query(keyword)))
        );

        SearchResponse<Map> response = client.search(request, Map.class);

        return response.hits().hits().stream()
                .map(hit -> {
                    Map<String, Object> source = hit.source();
                    News news = NewsConverter.fromMap(source);
                    if (hit.id() != null) {
                        news.setId(new ObjectId(hit.id()));
                    }
                    return news;
                })
                .collect(Collectors.toList());
    }

    public Map<String, Long> getSentimentStatsByKeyword(String keyword) throws IOException {
        SearchRequest request;

        if ("全部".equals(keyword)) {
            request = SearchRequest.of(s -> s
                    .index("news")
                    .size(0)
                    .query(q -> q.matchAll(m -> m))
                    .aggregations("sentiment_distribution", a -> a
                            .terms(t -> t
                                    .field("sentiment.keyword")
                                    .size(3)
                            )
                    )
            );
        } else {
            request = SearchRequest.of(s -> s
                    .index("news")
                    .size(0)
                    .query(q -> q
                            .bool(b -> b
                                    .must(m -> m
                                            .term(t -> t
                                                    .field("keywords.keyword")
                                                    .value(keyword)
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

        SearchResponse<Void> response = client.search(request, Void.class);

        StringTermsAggregate sentimentAgg = response.aggregations()
                .get("sentiment_distribution")
                .sterms();

        return sentimentAgg.buckets().array()
                .stream()
                .collect(Collectors.toMap(
                        b -> b.key().stringValue(),
                        b -> b.docCount()
                ));
    }

    public Map<String, Long> getTagStatsByKeyword(String keyword) throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .size(0)
                .query(q -> q
                        .term(t -> t
                                .field("keywords.keyword")
                                .value(keyword)
                        )
                )
                .aggregations("tag_stats", a -> a
                        .terms(t -> t
                                .field("tag.keyword")
                                .size(10000)
                        )
                )
        );

        SearchResponse<Void> response = client.search(request, Void.class);

        StringTermsAggregate tagsAgg = response.aggregations()
                .get("tag_stats")
                .sterms();

        return tagsAgg.buckets().array()
                .stream()
                .collect(Collectors.toMap(
                        b -> b.key().stringValue(),
                        b -> b.docCount()
                ));
    }

    public Map<String, Long> getKeywordStats() throws IOException {
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .size(0)
                .query(q -> q.matchAll(m -> m))
                .aggregations("keywords_stats", a -> a
                        .terms(t -> t
                                .field("keywords.keyword")
                                .size(10000)
                        )
                )
        );

        SearchResponse<Void> response = client.search(request, Void.class);

        StringTermsAggregate keywordsAgg = response.aggregations()
                .get("keywords_stats")
                .sterms();

        return keywordsAgg.buckets().array()
                .stream()
                .collect(Collectors.toMap(
                        b -> b.key().stringValue(),
                        b -> b.docCount()
                ));
    }

    public Map<String, Long> getRelatedKeywords(String keyword) throws IOException {
        // 1. 首先查询包含目标keyword的所有文档
        // 2. 然后对这些文档的所有keywords进行聚合统计
        SearchRequest request = SearchRequest.of(s -> s
                .index("news")
                .size(0)  // 不需要返回具体文档
                .query(q -> q
                        .term(t -> t
                                .field("keywords.keyword")
                                .value(keyword)
                        )
                )
                .aggregations("all_keywords", a -> a
                        .terms(t -> t
                                .field("keywords.keyword")
                                .size(10000)  // 设置足够大的size以获取所有关键词
                        )
                )
        );

        SearchResponse<Void> response = client.search(request, Void.class);

        StringTermsAggregate keywordsAgg = response.aggregations()
                .get("all_keywords")
                .sterms();

        return keywordsAgg.buckets().array()
                .stream()
                .collect(Collectors.toMap(
                        b -> b.key().stringValue(),
                        b -> b.docCount()
                ));
    }
}