<template>
  <div class="topic-analysis-container">
    <!-- 左侧分类导航 -->
    <div class="category-nav">
      <div class="nav-header">
        <h3>话题分类</h3>
        <el-button type="text" @click="refreshData">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>

      <div class="category-list">
        <el-button
            v-for="category in categories"
            :key="category.id"
            :type="activeCategory === category.id ? 'primary' : ''"
            round
            @click="changeCategory(category.id)"
            class="category-btn">
          {{ category.name }}
          <el-tag size="small" :type="getTagType(category.count)">
            {{ category.count }}
          </el-tag>
        </el-button>
      </div>
    </div>

    <!-- 右侧分析区域 -->
    <div class="analysis-content">
      <!-- 分类标题 -->
      <div class="category-title">
        <h2>{{ currentCategory?.name }} 分析</h2>
        <div class="stats">
          <span>共 {{ currentCategory?.count }} 条内容</span>
          <span>最后更新: {{ lastUpdateTime }}</span>
        </div>
      </div>

      <!-- 词云图 -->
      <el-card class="analysis-card">
        <template #header>
          <div class="card-header">
            <h3>热门词云</h3>
            <el-tag type="info">关键词提取</el-tag>
          </div>
        </template>
        <word-cloud style="height: 300px"/>
      </el-card>

      <!-- 情感分析 -->
      <div class="row">
        <el-card class="analysis-card half">
          <template #header>
            <div class="card-header">
              <h3>情感分布</h3>
              <el-tag type="info">情绪分析</el-tag>
            </div>
          </template>
          <SentimentChart :data="sentimentChartData" :height="250"/>
        </el-card>

        <el-card class="analysis-card half">
          <template #header>
            <div class="card-header">
              <h3>热度趋势</h3>
              <el-tag type="info">时间分布</el-tag>
            </div>
          </template>
          <div ref="trendChart" class="chart-container" style="height: 250px;"></div>
        </el-card>
      </div>

      <!-- 热门内容 -->
      <el-card class="analysis-card">
        <template #header>
          <div class="card-header">
            <h3>热门内容</h3>
            <div>
              <el-radio-group v-model="contentType" size="small">
                <el-radio-button label="posts">热帖</el-radio-button>
                <el-radio-button label="comments">热评</el-radio-button>
              </el-radio-group>
            </div>
          </div>
        </template>

        <div class="hot-content-list">
          <div v-for="item in hotContents" :key="item.id" class="content-item">
            <div class="content-main">
              <h4>{{ item.title }}</h4>
              <p>{{ item.content }}</p>
              <div class="content-footer">
                <span class="author">
                  <el-avatar :size="24" :src="item.avatar" />
                  {{ item.author }}
                </span>
                <span class="stats">
                  <el-tag :type="getSentimentLabel(item.sentiment).type">
                    {{ getSentimentLabel(item.sentiment).text }}
                  </el-tag>
                  <el-icon><View /></el-icon> {{ item.views }}
                  <el-icon><ChatDotRound /></el-icon> {{ item.comments }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import WordCloud from '@/components/WordCloud.vue'
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import {View,Refresh,ChatDotRound} from '@element-plus/icons-vue'
import 'echarts-wordcloud'
import SentimentChart from "@/components/SentimentChart.vue";
import {useSentimentData} from "@/composables/useSentimentData.js";

const {
  sentimentChartData,
  updateSentimentData
} = useSentimentData()

// 更新情绪数据（此为模拟值 - 应在 API 返回数据后调用）
updateSentimentData({ positive: 65, neutral: 15, negative: 20 })

// 热门内容标签情绪处理
const getSentimentLabel = (score) => {
  if (score > 0.6) return { text: '积极', type: 'success' }
  if (score < 0.4) return { text: '消极', type: 'danger' }
  return { text: '中性', type: 'info' }
}
// 模拟数据
const categories = ref([
  { id: 'tech', name: '科技', count: 1254 },
  { id: 'ent', name: '娱乐', count: 876 },
  { id: 'sports', name: '体育', count: 653 },
  { id: 'finance', name: '财经', count: 432 },
  { id: 'edu', name: '教育', count: 321 },
  { id: 'health', name: '健康', count: 287 }
])

const activeCategory = ref('tech')
const currentCategory = ref(null)
const lastUpdateTime = ref(new Date().toLocaleString())
const contentType = ref('posts')



// 模拟趋势数据
const trendData = ref([
  ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
  [120, 200, 150, 80, 70, 110, 130]
])

// 模拟热门内容
const hotContents = ref([
  {
    id: 1,
    title: '如何看待最新发布的深度学习框架？',
    content: '最新发布的深度学习框架在性能上有显著提升，特别是在大规模分布式训练方面...',
    author: 'AI研究员',
    avatar: 'https://pic1.zhimg.com/80/v2-6f7b4e3b4a5e4a0e0e0e0e0e0e0e0e0_720w.jpg',
    views: 1245,
    comments: 86,
    sentiment: 0.8
  },
  {
    id: 2,
    title: '机器学习在医疗领域的应用前景',
    content: '随着医疗数据的积累，机器学习在疾病诊断和药物研发方面展现出巨大潜力...',
    author: '医疗科技',
    avatar: 'https://pic1.zhimg.com/80/v2-6f7b4e3b4a5e4a0e0e0e0e0e0e0e0e0_720w.jpg',
    views: 987,
    comments: 54,
    sentiment: 0.9
  }
])

// 图表引用
const wordCloudChart = ref(null)
const sentimentChart = ref(null)
const trendChart = ref(null)

// 初始化图表
const initCharts = () => {


  // 趋势图
  const trendLine = echarts.init(trendChart.value)
  trendLine.setOption({
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: trendData.value[0]
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: trendData.value[1],
        type: 'line',
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#409EFF'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        }
      }
    ]
  })
}

// 切换分类
const changeCategory = (categoryId) => {
  activeCategory.value = categoryId
  currentCategory.value = categories.value.find(c => c.id === categoryId)
  // 这里实际项目中应该是API请求获取新数据
  refreshCharts()
}

// 刷新图表
const refreshCharts = () => {
  nextTick(() => {
    initCharts()
  })
}

// 刷新数据
const refreshData = () => {
  lastUpdateTime.value = new Date().toLocaleString()
  // 这里实际项目中应该是API请求
  refreshCharts()
}

// 获取标签类型
const getTagType = (count) => {
  if (count > 1000) return 'danger'
  if (count > 500) return 'warning'
  if (count > 200) return 'success'
  return 'info'
}

// 初始化
onMounted(() => {
  currentCategory.value = categories.value.find(c => c.id === activeCategory.value)
  initCharts()
})

// 监听窗口变化
window.addEventListener('resize', function() {
  if (wordCloudChart.value) echarts.getInstanceByDom(wordCloudChart.value)?.resize()
  if (sentimentChart.value) echarts.getInstanceByDom(sentimentChart.value)?.resize()
  if (trendChart.value) echarts.getInstanceByDom(trendChart.value)?.resize()
})


</script>

<style scoped>
.topic-analysis-container {
  display: flex;
  height: 100vh;
  background-color: #f5f7fa;
}

.category-nav {
  width: 220px;
  background-color: #fff;
  border-right: 1px solid #e6e6e6;
  padding: 15px;
  overflow-y: auto;
}

.nav-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}

.nav-header h3 {
  margin: 0;
  font-size: 16px;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.category-btn {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 10px 15px;
  text-align: left;
  margin :0;
}

.analysis-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

.category-title {
  margin-bottom: 20px;
}

.category-title h2 {
  margin: 0 0 5px 0;
}

.stats {
  font-size: 14px;
  color: #909399;
}

.stats span {
  margin-right: 15px;
}

.analysis-card {
  margin-bottom: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
}

.chart-container {
  width: 100%;
}

.row {
  display: flex;
  gap: 20px;
}

.half {
  flex: 1;
}

.hot-content-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.content-item {
  padding: 15px;
  background-color: #fafafa;
  border-radius: 4px;
  transition: all 0.3s;
}

.content-item:hover {
  background-color: #f0f0f0;
}

.content-main h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
}

.content-main p {
  margin: 0 0 10px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.content-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.author {
  display: flex;
  align-items: center;
  gap: 5px;
}

.stats {
  display: flex;
  align-items: center;
  gap: 10px;
}

</style>