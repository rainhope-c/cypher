////测试文件
//package com.example.Cypher;
//
//import com.example.Cypher.service.DataImportService;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;
//
//@SpringBootApplication
//public class DataImporterTestAplication {
//
//    public static void main(String[] args) {
//        SpringApplication.run(DataImporterTestAplication.class, args);
//    }
//
//    @Bean
//    public CommandLineRunner 测试数据导入(DataImportService 数据导入服务) {
//        return args -> {
//            System.out.println("=== 开始测试数据导入服务 ===");
//
//            // 测试新闻数据导入
////            String 新闻数据文件路径 = "src/main/resources/out/ai-2025-06-30_10-35-27.json"; // 替换为实际文件路径
////            System.out.println("\n1. 测试导入新闻数据...");
////            try {
////                数据导入服务.importNewsData(新闻数据文件路径);
////                System.out.println("新闻数据导入测试完成");
////            } catch (Exception e) {
////                System.err.println("新闻数据导入出错: " + e.getMessage());
////            }
//
//            // 测试时间线数据导入
//            String 时间线数据文件路径 = "src/main/resources/out/timeline.json"; // 替换为实际文件路径
//            System.out.println("\n2. 测试导入时间线数据...");
//            try {
//                数据导入服务.importTimelineData(时间线数据文件路径);
//                System.out.println("时间线数据导入测试完成");
//            } catch (Exception e) {
//                System.err.println("时间线数据导入出错: " + e.getMessage());
//            }
//
//            System.out.println("\n=== 数据导入服务测试结束 ===");
//        };
//    }
//}