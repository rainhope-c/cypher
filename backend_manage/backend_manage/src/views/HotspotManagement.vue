<template>
  <div class="hotspot-management">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <h2>舆情热点管理</h2>
          <el-button type="primary" @click="showAddDialog">新增热点</el-button>
        </div>
      </template>

      <!-- 搜索和过滤 -->
      <div class="filter-container">
        <el-input
            v-model="searchQuery"
            placeholder="搜索标题或内容"
            style="width: 300px"
            clearable
            @clear="handleSearchClear"
            @keyup.enter="fetchHotspots"
        />
        <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="fetchHotspots"
        />
        <el-button type="primary" @click="fetchHotspots">搜索</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
          :data="hotspots"
          border
          style="width: 100%"
          v-loading="loading"
      >
        <el-table-column prop="date" label="日期" width="180" sortable />
        <el-table-column prop="title" label="标题" width="300" />
        <el-table-column prop="source" label="来源" width="120" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)"
            >编辑</el-button
            >
            <el-button
                size="small"
                type="danger"
                @click="handleDelete(scope.row._id)"
            >删除</el-button
            >
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchHotspots"
            @current-change="fetchHotspots"
        />
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="50%"
        @closed="resetForm"
    >
      <el-form
          ref="hotspotForm"
          :model="currentHotspot"
          :rules="rules"
          label-width="100px"
      >
        <el-form-item label="日期" prop="date">
          <el-input v-model="currentHotspot.date" />
        </el-form-item>
        <el-form-item label="来源" prop="source">
          <el-input v-model="currentHotspot.source" />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="currentHotspot.title" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
              v-model="currentHotspot.content"
              type="textarea"
              :rows="5"
          />
        </el-form-item>
        <el-form-item label="URL" prop="url">
          <el-input v-model="currentHotspot.url" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 数据状态
const hotspots = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')
const dateRange = ref([])

// 对话框状态
const dialogVisible = ref(false)
const currentHotspot = ref({
  date: '',
  source: '',
  title: '',
  content: '',
  url: ''
})
const hotspotForm = ref(null)

// 表单验证规则
const rules = {
  date: [{ required: true, message: '请输入日期', trigger: 'blur' }],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  url: [
    { required: true, message: '请输入URL', trigger: 'blur' },
    {
      pattern: /^https?:\/\/[^\s/$.?#].[^\s]*$/,
      message: '请输入有效的URL',
      trigger: 'blur'
    }
  ]
}

// 计算属性
const dialogTitle = computed(() => {
  return currentHotspot.value._id ? '编辑热点' : '新增热点'
})

// 方法
const fetchHotspots = async () => {
  try {
    loading.value = true
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      search: searchQuery.value
    }

    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }

    const response = await axios.get('http://localhost:3001/api/news', { params })
    hotspots.value = response.data.items
    total.value = response.data.total
  } catch (error) {
    ElMessage.error('获取数据失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  currentHotspot.value = {
    date: new Date().toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      hour12: false
    }),
    source: '',
    title: '',
    content: '',
    url: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  currentHotspot.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这条记录吗?', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
      .then(async () => {
        try {
          await axios.delete(`http://localhost:3001/api/news/${id}`)
          ElMessage.success('删除成功')
          fetchHotspots()
        } catch (error) {
          ElMessage.error('删除失败: ' + error.message)
        }
      })
      .catch(() => {})
}

const submitForm = async () => {
  try {
    await hotspotForm.value.validate()
    loading.value = true

    if (currentHotspot.value._id) {
      // 更新
      await axios.put(
          `http://localhost:3001/api/news/${currentHotspot.value._id}`,
          currentHotspot.value
      )
      ElMessage.success('更新成功')
    } else {
      // 新增
      await axios.post(
          'http://localhost:3001/api/news',
          currentHotspot.value
      )
      ElMessage.success('添加成功')
    }

    dialogVisible.value = false
    fetchHotspots()
  } catch (error) {
    if (error.name !== 'ValidationError') {
      ElMessage.error('操作失败: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  hotspotForm.value?.resetFields()
}

const handleSearchClear = () => {
  fetchHotspots()
}

// 生命周期钩子
onMounted(() => {
  fetchHotspots()
})
</script>


<style scoped>
.hotspot-management {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filter-container {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>