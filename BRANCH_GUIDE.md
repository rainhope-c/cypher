# 🗄️ db 分支说明文档

## 📌 项目数据库结构

- **MongoDB**：用于存储原始数据，支持便捷的增删改查操作  
- **Elasticsearch (ES)**：用于实时全文搜索与数据分析，MongoDB 数据通过同步程序自动传输至 ES 中

---

## 🔁 数据同步说明

- 云端路径：`/cypher/cloud_connect/`  
- 说明：**请勿在本地运行此路径下的文件！**  
- 功能：负责 MongoDB 与 Elasticsearch 间的数据实时同步

---

## 🔍 搜索模块（Elasticsearch）

文件路径：`/db_part/src/main/java/es_part/`

- `es_search.java`：实现了对以下字段的搜索：
  - `title`（标题）
  - `content`（正文）
  - `source`（新闻来源）

---

## 📝 MongoDB 数据导入模块

文件路径：`/db_part/src/main/java/mongo_part/`

- `MongoDBJsonImporter.java`：支持将 `.json` 文件批量导入 MongoDB  
- `MongoDBExample.java`：示例代码，用于单条数据插入 MongoDB

---

## 🔄 数据处理流程
```mermaid
graph TD
    A[每天 8:00 自动刷新] --> C[后端爬取舆情数据并规范化处理]
    B[用户点击刷新] --> C
    C --> D[写入 MongoDB]
    D --> E[格式校验]
    E --> F[自动记录 createdAt]
    F --> G[同步至 Elasticsearch]
    G --> H[ES 提供全文搜索与分析]
    H --> I[返回前端]
    
    style A fill:#f9f,stroke:#333
    style B fill:#f9f,stroke:#333
    style I fill:#bbf,stroke:#333
```

此外：
- 所有数据在存入 MongoDB 后 **保留 7 天**（暂定）
- 超期数据自动从 MongoDB 与 ES 中清除（保障时效性）

---

## 📦 数据结构与格式规范

### 🧩 MongoDB 插入数据格式（JSON Schema）

```json
{
  "$jsonSchema": {
    "bsonType": "object",
    "required": ["date", "title", "url"],
    "properties": {
      "date": {
        "bsonType": "string",
        "description": "日期字符串（如 2025年06月01日 08:00）"
      },
      "source": {
        "bsonType": "string",
        "description": "新闻来源"
      },
      "title": {
        "bsonType": "string",
        "minLength": 5,
        "maxLength": 200,
        "description": "标题长度限制为 5~200 个字符"
      },
      "content": {
        "bsonType": "string",
        "description": "新闻正文内容"
      },
      "url": {
        "bsonType": "string",
        "pattern": "^https?://[^\\s/$.?#].[^\\s]*$",
        "description": "需为有效的 URL 格式"
      },
      "createdAt": {
        "bsonType": "date",
        "description": "记录插入时间"
      }
    }
  }
}
```
# 📚 Elasticsearch 索引映射（Mapping）
```json
PUT /news
{
  "settings": {
    "number_of_shards": 3,
    "number_of_replicas": 1,
    "analysis": {
      "analyzer": {
        "default": {
          "type": "ik_max_word",
          "tokenizer": "ik_max_word"
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "date": {
        "type": "date",
        "format": "yyyy年MM月dd日 HH:mm||yyyy-MM-dd HH:mm:ss||epoch_millis"
      },
      "source": {
        "type": "keyword",
        "fields": {
          "text": { "type": "text" }
        }
      },
      "title": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart",
        "fields": {
          "keyword": {
            "type": "keyword",
            "ignore_above": 256
          }
        }
      },
      "content": {
        "type": "text",
        "analyzer": "ik_max_word",
        "search_analyzer": "ik_smart"
      },
      "url": {
        "type": "keyword"
      },
      "createdAt": {
        "type": "date"
      }
    }
  }
}
```
---
# 📎 小贴士
- 💡 使用 IK 中文分词器提升搜索效果
- 🧪 所有测试建议使用 news 索引
- ✅ 前端提交搜索请求将自动生成对应 ES 查询指令（例如根据标题、来源、时间范围等）
---
如需更多帮助，请联系数据库模块负责人。✉️
