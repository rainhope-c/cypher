<template>
  <!-- 顶部卡片 -->
  <el-card style="height: 120px">
    <div class="card-header">
      <h1 class="title">新闻数据管理系统</h1>
    </div>

    <div class="two_button">
      <el-button @click="goBackHome" style="background: #0084ff;color: white">
        返回首页
      </el-button>
      <el-button :loading="loading" @click="fetchData">
        🔄 刷新数据
      </el-button>
      <el-button type="success" :loading="loading" @click="addDummy">
        ➕ 添加测试新闻
      </el-button>
    </div>
  </el-card>

  <!-- 主体区域 -->
  <div class="article-manager">
    <!-- 弹出新闻添加表单窗口 (Element Plus Dialog) -->
    <el-dialog
        v-model="showAddForm"
        title="添加新闻"
        width="1000px"
        :close-on-click-modal="false"
        @close="showAddForm = false"
    >
      <!-- 表单组件 (NewsForm.vue) -->
      <NewsForm @submitted="handleAddSuccess"
      @cancel="showAddForm=false"/>
    </el-dialog>
    <!-- 编辑弹窗 -->
    <el-dialog
        v-model="showEditForm"
        title="编辑新闻"
        width="1000px"
        :close-on-click-modal="false"
        @close="showEditForm = false"
    >
      <NewsForm
          :mode="'edit'"
          :initialData="editingNews"
          @update="handleUpdateSuccess"
          @cancel="showEditForm = false"
      />
    </el-dialog>

    <!-- 错误提示 -->
    <div v-if="error" class="error-message">
      {{ error }}
    </div>

    <!-- 表格内容 -->
    <el-table
        v-if="articles.length && !loading"
        :data="paginatedArticles"
        border
        stripe
        height="700px"
        style="width: 100%"
    >
      <el-table-column type="index" label="ID" width="60" align="center" />
      <el-table-column prop="time" label="日期" width="220" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="from" label="来源" width="280" />
      <el-table-column label="URL" width="100" align="center">
        <template #default="{ row }">
          <a :href="row.url" target="_blank">查看</a>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right" align="center">
        <template #default="{ row }">
          <el-button
              link
              type="primary"
              size="small"
              @click="edit(row)"
          >编辑</el-button>
          <el-button
              link
              type="danger"
              size="small"
              @click="remove(row)"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
        v-if="articles.length"
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="articles.length"
        layout="prev, pager, next"
        background
        style="margin-top: 20px; display: flex; justify-content: center;"
    />
    <div v-else-if="loading" class="loading-indicator">
      加载中...
    </div>

    <p v-else>暂无数据</p>
  </div>
</template>

<script setup>
import { ref, onMounted ,computed} from 'vue'
import NewsForm from '@/components/NewsForm.vue'
import NewsService from '@/api/news.js'
import {ElMessage,ElMessageBox} from "element-plus";
import {useRouter} from "vue-router";
const router = useRouter()

const goBackHome =() =>{
  router.push('/')
}
// 数据
const articles = ref([])
const loading = ref(false)
const error = ref(null)
const showAddForm = ref(false)

// 获取新闻列表
const fetchData = async () => {
  loading.value = true
  error.value = null
  try {
    const data = await NewsService.getAllNews()
    console.log('API返回数据:', data)
    articles.value = data.reverse()
  } catch (err) {
    console.error('完整错误:', err)
    error.value = '加载数据失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 页面挂载时加载一次数据
onMounted(fetchData)

// 添加示例新闻（用于测试）
const addDummy = () => {
  console.log('点击了添加按钮')
  showAddForm.value = true
}

// 点击 <NewsForm /> 成功提交后
const handleAddSuccess = () => {
  showAddForm.value = false
  fetchData() // 重新加载新闻数据
}

//编辑完成后
const handleUpdateSuccess = (updatedData)=>{
  showEditForm.value = false
  //接口添加在这里

  fetchData()
}

const currentPage = ref(1)
const pageSize = ref(40)
const paginatedArticles = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return articles.value.slice(start, end)
})
//编辑弹窗控制
const showEditForm = ref(false)

//当前要编辑的新闻
const editingNews = ref(null)

// 编辑新闻（暂未实现）
const edit = (article) => {
  console.log('编辑数据调用正确: article.title =', article.title)
  editingNews.value = {...article}
  showEditForm.value = true
}

// 删除新闻（暂未实现）
const remove = async (article) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除《${article.title}》这条新闻吗？`,
        '删除确认',
        {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning',
        }
    )

    const result = await NewsService.deleteNewsByTitle(article.title)
    console.log("删除接口返回：", result)

    if (result.includes('删除成功')) {
      ElMessage.success(result)
      fetchData() // 刷新表格数据
    } else {
      ElMessage.warning(result)
    }

  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除请求失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: center;
  height: 50px;
  box-shadow: none !important;
  border: none !important;
}

.title {
  margin-top: 0;
}

.two_button {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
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
  color: orange;
  text-decoration: none;
}

a:visited {
  color: orange;
}

a:hover {
  text-decoration: underline;
}
</style>