package com.example.Cypher.controller;

import com.example.Cypher.model.Timeline;
import com.example.Cypher.repository.TimelineRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/timelines") // 修正为时间线专用路径
public class TimelineController {

    private static final Logger logger = LoggerFactory.getLogger(TimelineController.class);
    private final TimelineRepository timelineRepository;

    // 修正构造函数名称（首字母大写）
    public TimelineController(TimelineRepository timelineRepository) {
        this.timelineRepository = timelineRepository;
    }

    /**
     * 直接调用即可
     * @return
     *[
     *   {
     *     "title": "示例时间线1",
     *     "events": [
     *       {
     *         "stage": "阶段1",
     *         "summary": "事件开始",
     *         "time": "2023-01-01"
     *       },
     *       {
     *         "stage": "阶段2",
     *         "summary": "事件发展",
     *         "time": "2023-01-02"
     *       }
     *     ],
     *     "id": {
     *       "timestamp": 1751617946,
     *       "date": "2025-07-04T08:32:26.000+00:00"
     *     }
     *   },
     *   {
     *     "title": "示例时间线2",
     *     "events": [
     *       {
     *         "stage": "初始阶段",
     *         "summary": "项目启动",
     *         "time": "2023-02-01"
     *       },
     *       {
     *         "stage": "中期阶段",
     *         "summary": "项目进展",
     *         "time": "2023-03-01"
     *       }
     *     ],
     *     "id": {
     *       "timestamp": 1751617946,
     *       "date": "2025-07-04T08:32:26.000+00:00"
     *     }
     *   }
     * ]
     */

    @GetMapping
    public ResponseEntity<List<Timeline>> getAllTimelines() {
        logger.info("获取所有时间线数据的方法被调用");

        List<Timeline> timelines = timelineRepository.findAllTimelines();
        return ResponseEntity.ok(timelines);
    }
}