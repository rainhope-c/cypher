<template>
  <div class="event-container">
    <!-- 事件列表页 -->
    <div v-if="!selectedEvent" class="event-list-page">
      <h2 class="page-title">热点事件时间轴</h2>

      <div class="event-list">
        <el-card
            v-for="(event,index) in paginatedEvents"
            :key="event.id"
            class="event-card"
            shadow="hover"
            @click="selectEvent(event)"
            :style="{backgroundColor: getRandomColor(index)}">
          <div class="event-card-content">
            <div class="event-header">
              <h3>{{ event.title }}</h3>
            </div>
            <div class="event-footer">
              <span class="time-range">
                <el-icon><Clock /></el-icon>
                {{ formatDate(event.startTime) }} 至 {{ formatDate(event.endTime) }}
              </span>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 分页组件 -->
      <div class="pagination">
        <el-pagination
            background
            layout="prev, pager, next"
            :total="events.length"
            :page-size="pageSize"
            :current-page="currentPage"
            @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 事件详情页 -->
    <div v-else class="event-detail-page">
      <div class="detail-header">
        <el-button type="text" @click="backToList" class="back-btn">
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
        <h2>{{ selectedEvent.title }}</h2>
      </div>

      <div class="detail-content">
        <!-- 时间轴 -->
        <el-card class="timeline-card">
          <template #header>
            <div class="card-header">
              <h3>📅 事件时间轴</h3>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
                v-for="(node, index) in selectedEvent.timeline"
                :key="index"
                :timestamp="formatDetailDate(node.time)"
                placement="top"
                :color="getRandomColor(index + selectedEvent.id)"
                :hollow="index === selectedEvent.timeline.length - 1">
              <el-card shadow="hover">
                <h4>{{ node.title }}</h4>
                <p>{{ node.description }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed ,onMounted} from 'vue'
import { Clock, ArrowLeft } from '@element-plus/icons-vue'
import TimelineService from "@/api/timelines.js";

const getRandomColor = (seed) => {
  const hue = Math.floor(Math.random() * 360)
  const saturation = 80 // 控制鲜艳程度
  const lightness = 85 // 控制明亮程度 - 越大越白
  return `hsl(${hue}, ${saturation}%, ${lightness}%)`
}

const events = ref([])

const selectedEvent = ref(null)
const currentPage = ref(1)
const pageSize = 9 // 每页显示9个事件

// 计算当前页的事件数据
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return events.value.slice(start, end)
})

// 选择事件
const selectEvent = (event) => {
  selectedEvent.value = event
}

// 返回列表
const backToList = () => {
  selectedEvent.value = null
}

// 切换页面
const handlePageChange = (page) => {
  currentPage.value = page
}

// 时间格式化函数
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const formatDetailDate = (dateStr) => {
  const date = new Date(dateStr)
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 周${weekdays[date.getDay()]}`
}
onMounted(async ()=>{
  try {
    const rawData = await TimelineService.getAllTimelines()

    events.value = rawData.map((item,idx)=>({
      id: `timeline-${item.id || idx}`,
      title: item.title || `时间线 ${idx + 1}`,
      description: `共 ${item.events.length} 条事件`,
      startTime: item.events[0]?.time || '',
      endTime: item.events[item.events.length - 1]?.time || '',
      timeline: item.events.map(ev => ({
        time: ev.time,
        title: ev.stage,
        description: ev.summary
      }))
    }))
  }catch (err) {
    console.error('❌ 获取时间线失败:', err)
  }
})

</script>

<style scoped>
.event-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.event-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr); /* 九宫格布局，每行3个 */
  gap: 20px;
}

.event-card {
  cursor: pointer;
  transition: all 0.3s;
  height: 150px; /* 固定卡片高度 */
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 16px;
}

.event-card-content {
  display: flex;
  flex-direction: column;
  justify-content: space-between; /* 确保内容分布在顶部和底部 */
  height: 100%; /* 确保内容占满卡片高度 */
}

.event-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.event-header {
  display: flex;
  justify-content: space-between;
  margin: 0;
  align-items: center;
}

.event-header h3 {
  margin: 0;
  font-size: 16px;
  justify-content: center;
}

.event-footer {
  margin-top: auto; /* 确保时间部分始终在底部 */
  display: flex;
  justify-content: flex-start;
  font-size: 12px;
  color: #909399;
  align-items: center;
}

.event-footer span {
  display: flex;
  align-items: center;
}

.event-footer .el-icon {
  margin-right: 5px;
}

/* 分页样式 */
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 详情页 */
.detail-header {
  margin-bottom: 30px;
  position: relative;
}

.detail-header h2 {
  text-align: center;
  margin: 10px 0;
}

.back-btn {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.timeline-card .el-timeline {
  padding-left: 20px;
}

.timeline-card .el-card {
  margin-bottom: 10px;
}

.timeline-card h4 {
  margin: 0 0 8px 0;
  font-size: 15px;
}

.timeline-card p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.time-range{
  margin-top: 70px;
  margin-left: 70px;
  color: #1a1a1a;
}
</style>