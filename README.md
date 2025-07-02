

# 舆情热点关注站（Cypher）

## 项目简介
Cypher 是一个专注于舆情热点监测与分析的开源项目，整合了网络爬虫、自然语言处理和可视化展示等功能。系统通过爬取主流新闻平台数据，进行关键词提取与情感分析，最终以热力图、词云和时间线等形式展示热点事件。

## 技术架构
- **前端**：Vue 3 + Vite 框架构建响应式界面
- **后端**：Spring Boot 提供 RESTful API 接口
- **数据存储**：MongoDB 存储原始新闻数据，Elasticsearch 支持全文检索
- **分析模块**：TextRank 关键词提取，AI 情感分析

## 核心功能
1. **多平台新闻爬取**
   - 支持新浪、人民网等主流媒体
   - 可定制爬取时间范围与关键词

2. **智能分析**
   - 自动提取新闻关键词
   - AI 情感分析与摘要生成

3. **可视化展示**
   - 热点事件排行
   - 词云与情感趋势图
   - 时间线事件追踪

4. **数据同步**
   - MongoDB 与 Elasticsearch 数据双向同步
   - 支持 JSON 数据导入导出

## 快速启动
```bash
# 启动后端服务
cd cypher && mvn spring-boot:run

# 启动前端界面
cd ../cypher_face && npm run dev
```

## API 示例
```java
// 爬虫接口
@PostMapping("/crawl")
public ResponseEntity<?> crawl(@RequestBody SpiderRequest request)

// 热点数据接口
@GetMapping("/hotspot/list")
public List<HotTopic> getHotTopics()

// MongoDB 导入接口
@PostMapping("/import")
public ResponseEntity<String> importJsonToMongoDB()
```

## 项目结构
```
.
├── cypher          # 核心服务模块
├── cypher_face     # 前端可视化界面
├── Crawler         # 网络爬虫组件
├── db_part         # 数据库操作模块
└── cloud_connect   # 数据同步服务
```

## 贡献指南
1. Fork 项目并创建新分支
2. 修改代码后推送至你的仓库
3. 提交 Pull Request 并描述变更内容
4. 确保包含完整文档更新

## 许可协议
本项目采用 Apache 2.0 许可协议，详情请参考 LICENSE 文件。