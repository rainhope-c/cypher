
<template>
  <div class="article-manager">
    <h1>📰 新闻数据管理系统</h1>
    <div>
      <button @click="fetchData" :disabled="loading">
        {{ loading ? '加载中...' : '🔄 刷新数据' }}
      </button>
      <button @click="addDummy" :disabled="loading">
        ➕ 添加测试新闻
      </button>
    </div>

    <div v-if="error" class="error-message">
      {{ error }}
    </div>

    <table v-if="articles.length && !loading">
      <thead>
      <tr>
        <th>ID</th>
        <th>日期</th>
        <th>标题</th>
        <th>来源</th>
        <th>URL</th>
        <th>操作</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="article in articles" :key="article.id">
        <td>{{ article.id }}</td>
        <td>{{ article.date }}</td>
        <td>{{ article.title }}</td>
        <td>{{ article.source }}</td>
        <td><a :href="article.url" target="_blank">查看</a></td>
        <td>
          <button @click="edit(article)">编辑</button>
          <button @click="remove(article.id)">删除</button>
        </td>
      </tr>
      </tbody>
    </table>

    <div v-else-if="loading" class="loading-indicator">
      加载中...
    </div>

    <p v-else>暂无数据</p>
  </div>
</template>

<script>
import { ref } from 'vue';
import NewsService from '@/api/news.js';

export default {
  setup() {
    const articles = ref([]);
    const loading = ref(false);
    const error = ref(null);

    const fetchData = async () => {
      loading.value = true;
      error.value = null;
      try {
        const data = await NewsService.getAllNews();
        console.log('API返回数据:', data); // 添加这行
        articles.value = data;
      } catch (err) {
        console.error('完整错误:', err);
      } finally {
        loading.value = false;
      }
    };
    // 在调用API的地方添加
    NewsService.getAllNews()
        .then(data => console.log('获取数据成功:', data))
        .catch(err => console.error('完整错误详情:', err));

    fetchData();

    return { articles, loading, error, fetchData, remove, addDummy, edit };
  }
};
</script>

<style scoped>
/* 原有样式保持不变 */

.error-message {
  color: #ff4444;
  margin: 1rem 0;
  padding: 0.5rem;
  background: #ffeeee;
  border: 1px solid #ffcccc;
  border-radius: 4px;
}

.loading-indicator {
  margin: 1rem 0;
  padding: 1rem;
  text-align: center;
  color: #666;
}
</style>