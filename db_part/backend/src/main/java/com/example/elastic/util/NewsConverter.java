//从es来的数据进行格式的转换
package com.example.elastic.util;

import com.example.model.News;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.Map;

public class NewsConverter {

    public static News fromMap(Map<String, Object> map) {
        News news = new News();

        // 处理ID字段
        Object idObj = map.get("_id");
        String idStr = idObj != null ? idObj.toString() : null;
        news.setId(idStr != null && ObjectId.isValid(idStr) ? new ObjectId(idStr) : new ObjectId());

        // 设置其他字段
        news.setTitle(getStringValue(map, "title"));
        news.setUrl(getStringValue(map, "url"));
        news.setTime(getStringValue(map, "time"));
        news.setFrom(getStringValue(map, "from"));
        news.setSummary(getStringValue(map, "summary"));
        news.setKeywords(getListValue(map, "keywords"));
        news.setSentiment(getStringValue(map, "sentiment"));
        news.setTag(getStringValue(map, "tag"));
        news.setTrend(getStringValue(map, "trend"));

        return news;
    }

    private static String getStringValue(Map<String, Object> map, String key) {
        return map.containsKey(key) ? map.get(key).toString() : null;
    }

    @SuppressWarnings("unchecked")
    private static List<String> getListValue(Map<String, Object> map, String key) {
        return map.containsKey(key) ? (List<String>) map.get(key) : null;
    }
}