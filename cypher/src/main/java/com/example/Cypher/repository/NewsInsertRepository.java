package com.example.Cypher.repository;

import org.bson.Document;

public interface NewsInsertRepository {
    String insertNews(Document newsData);
}
