package com.example.Cypher.repository;

import org.bson.Document;

public interface NewsManagerRepository {
    String insertNews(Document newsData);
    boolean deleteNewsByTitle(String title);
}
