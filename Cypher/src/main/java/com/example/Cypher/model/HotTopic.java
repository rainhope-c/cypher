package com.example.Cypher.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class HotTopic {      //热点事件类，在之后的开发中可以将爬虫到的信息及整理出的数据放在这里面
    private String title;
    private int heatScore; //热点值，可以通过特定算法来实现
    private String description;
    private String info_from;
}
