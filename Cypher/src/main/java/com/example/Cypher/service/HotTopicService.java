package com.example.Cypher.service;

import com.example.Cypher.model.HotTopic;
import com.example.Cypher.repository.HotTopicRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.web.SpringDataWebProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HotTopicService {

    @Autowired
    private HotTopicRepository hotTopicRepository;

    //保存单个热点数据
    public HotTopic save(HotTopic hotTopic) {
        HotTopic hotTopic1 = hotTopicRepository.findBySourceUrl(hotTopic.getSourceUrl());
        //if (existingTopic != null)
        return hotTopicRepository.save(hotTopic);
    }

    // 根据关键词查询热点数据
    public List<HotTopic> getHotTopicsByKeyword(String keyword) {
        return hotTopicRepository.findByKeywordContaining(keyword);
    }

    // 获取所有热点数据（分页）
    public Page<HotTopic> getAllHotTopics(SpringDataWebProperties.Pageable pageable) {
        return hotTopicRepository.findAll((Pageable) pageable);
    }

    // 其他CRUD操作...
    public Optional<HotTopic> getHotTopicById(String id) {
        return hotTopicRepository.findById(id);
    }

    public void deleteHotTopic(String id) {
        hotTopicRepository.deleteById(id);
    }
}
