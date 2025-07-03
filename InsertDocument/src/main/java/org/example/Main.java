package org.example;

public class Main {
    public static void main(String[] args) {
        System.out.println("开始导入JSON数据到MongoDB...");
        try {
            MongoDBJsonImporter.ImportJson();
            System.out.println("数据导入完成！");
        } catch (Exception e) {
            System.err.println("数据导入过程中发生错误:");
            e.printStackTrace();
        }
    }
}