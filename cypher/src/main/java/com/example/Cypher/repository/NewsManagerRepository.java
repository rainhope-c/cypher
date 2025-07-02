package com.example.Cypher.repository;

import org.bson.Document;

import java.util.Map;

public interface NewsManagerRepository {
    String insertNews(Document newsData);
    boolean deleteNewsByTitle(String title);
    boolean updateNewsByTitle(String title, Map<String, Object> updates);
}
