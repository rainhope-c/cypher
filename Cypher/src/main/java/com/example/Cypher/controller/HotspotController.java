package com.example.Cypher.controller;

import com.example.Cypher.model.HotTopic;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/hotspot")

public class HotspotController {
    @GetMapping("/list")
    public List<HotTopic> getHotTopics() {
        return Arrays.asList(
                //new HotTopic("武汉大学食堂砍人事件",114514,"杀人了","武汉大学C3宿舍群")
        );
    }
}
