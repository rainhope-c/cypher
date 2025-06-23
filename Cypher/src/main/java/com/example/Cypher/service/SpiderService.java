package com.example.Cypher.service;

import com.example.Cypher.model.SpiderRequest;
import org.springframework.stereotype.Service;

@Service

public class SpiderService {
    public String submitCrawlTask(SpiderRequest request){
        String taskId= "SPIDER-" + System.currentTimeMillis();
        return taskId;
    }
}
