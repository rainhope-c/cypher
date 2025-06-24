package com.example.Cypher.repository;

import com.example.Cypher.model.HotTopic;
import com.example.Cypher.repository.HotTopicRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository

public interface HotTopicRepository extends JpaRepository<HotTopic,Long>{
    List<HotTopic> findByKeywordContain(String keyword);
    HotTopic findBySourceUrl(String sourceUrl);
}
