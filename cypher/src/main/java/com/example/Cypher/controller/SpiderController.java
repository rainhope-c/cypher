package com.example.Cypher.controller;

import com.example.Cypher.model.SpiderRequest;
import com.example.Cypher.service.SpiderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("api/spider")

public class SpiderController {

    @Autowired
    private SpiderService spiderService;

    @PostMapping("/crawl")
    public ResponseEntity<Map<String,Object>> crawl(@RequestBody SpiderRequest request){
        try{
            //String taskId=spiderService.submitCrawlTask(request);
            Map<String,Object> response = new HashMap<>();
            //response.put("data", Collections.singletonMap("taskId", taskId));
            return ResponseEntity.ok(response);
        }catch(Exception e){
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
