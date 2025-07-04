package com.example.Cypher.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.File;
import java.io.IOException;

public class JsonController {
    private static String Filepath1;
    private static String Filepath2;

    public static void splitJsonArrayFile(String inputFilePath, String outputFilePath1, String outputFilePath2) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        // 读取原始 JSON 数组文件
        JsonNode root = mapper.readTree(new File(inputFilePath));
        if (!root.isArray()) {
            throw new IllegalArgumentException("JSON root 不是数组");
        }

        ArrayNode array = (ArrayNode) root;
        int total = array.size();
        int mid = total / 2;

        // 分成两部分
        ArrayNode part1 = mapper.createArrayNode();
        ArrayNode part2 = mapper.createArrayNode();

        for (int i = 0; i < total; i++) {
            if (i < mid) {
                part1.add(array.get(i));
            } else {
                part2.add(array.get(i));
            }
        }

        // 写入两个输出文件
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputFilePath1), part1);
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(outputFilePath2), part2);
        Filepath1=outputFilePath1;
        Filepath2=outputFilePath2;
    }

    public String getFilepath1() {
        return Filepath1;
    }
    public String getFilepath2() {
        return Filepath2;
    }
}

