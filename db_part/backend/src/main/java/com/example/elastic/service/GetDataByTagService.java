package com.example.elastic.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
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
}