package com.example.Cypher.repository;

import com.example.Cypher.model.HotTopic;
import com.example.Cypher.repository.HotTopicRepository;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotTopicRepository extends MongoRepository<HotTopic,String>{
    List<HotTopic> findByKeywordContaining(String keyword);
    HotTopic findBySourceUrl(String sourceUrl);
}
