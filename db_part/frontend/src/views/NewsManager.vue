<template>
  <el-card >
      <div class="card-header">
        <h1>新闻数据管理系统</h1>
      </div>
    <div class="two_button">
      <!-- <button onclick="console.log('test')">测试</button> -->
      <button class="slice_button" @click="fetchData" :disabled="loading">
        {{ loading ? '加载中...' : '🔄 刷新数据' }}
      </button>
      <button @click="addDummy" :disabled="loading">
        ➕ 添加测试新闻
      </button>
    </div>
  </el-card>
    <div class="article-manager">
  <AddNewsForm 
    v-model="showAddForm"
    @success="handleAddSuccess"
  />
    <div v-if="error" class="error-message">
      {{ error }}
    </div>

      <el-table
          :data="articles"
          border
          stripe
          style="width: 100%"
          height="800px"
          v-if="articles.length && !loading"
      >
        <!-- 固定表头通过设置 height 来实现（自动固定表头） -->

        <!-- 表格列 -->
        <el-table-column type="index" prop="id" label="ID" width="80" header-align="center" align="center" />
        <el-table-column prop="time" label="日期" width="180" header-align="center" />
        <el-table-column prop="title" label="标题" min-width="200" header-align="center" />
        <el-table-column prop="from" label="来源" width="180" header-align="center" />
        <el-table-column label="URL" width="100"header-align="center" align="center" >
          <template #default="{ row }">
            <a :href="row.url" target="_blank">查看</a>
          </template>
        </el-table-column>

        <!-- 操作列，固定在右侧 -->
        <el-table-column fixed="right" label="操作" width="150" header-align="center" align="center" >
          <template #default="{ row }" >
            <el-button link type="primary" size="small" @click="edit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="remove(row)">删除</el-button>
          </template>

        </el-table-column>
      </el-table>

    <div v-else-if="loading" class="loading-indicator">
      加载中...
    </div>

    <p v-else>暂无数据</p>
  </div>
</template>

<script>
import { ref } from 'vue';
import NewsService from '@/api/news.js';
import AddNewsForm from '@/components/AddNewsForm.vue';


export default {
  components:{
    AddNewsForm,
  },
setup() {
  const articles = ref([]);
  const loading = ref(false);
  const error = ref(null);
  const showAddForm = ref(false);

  const fetchData = async () => {
    loading.value = true;
    error.value = null;
    try {
      const data = await NewsService.getAllNews();
      console.log('API返回数据:', data);
      articles.value = data;
    } catch (err) {
      console.error('完整错误:', err);
    } finally {
      loading.value = false;
    }
  };

  fetchData();

  const addDummy = () => {
    console.log("点击了添加按钮"); // ✅ 现在能看到这条日志了
    showAddForm.value = true;
  };

  const handleAddSuccess = () => {
    showAddForm.value = false;  // ✅ 添加成功后关闭表单
    fetchData();                // ✅ 刷新数据
  };

  const edit = (article) => {
    console.log("编辑数据调用正确:article ", article.id);
  };

  const remove = (article) => {
    console.log("删除数据调用正确:article ", article.id);
  };

  return {
    articles,
    loading,
    error,
    fetchData,
    remove,
    addDummy,
    edit,
    showAddForm,
    handleAddSuccess // ✅ 别忘了也要返回这个函数
  };
}


};
</script>

<style scoped>
/* 原有样式保持不变 */
.card-header{
  display: flex;
  justify-content: center;
  height: 30px;
  box-shadow: none !important;
  border: none !important;
}


.slice_button{
  display: flex;
  align-items: center;

}

.two_button{
  display: flex;
  justify-content: center;
  gap:20px;
  margin-top:10px;
}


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

a {
  color: orange; /* Element Plus 默认主题蓝色 */
  text-decoration: none;
}

a:visited {
  color: orange; /* 保持访问前后的颜色一样 */
}

a:hover {
  text-decoration: underline;
}
</style>