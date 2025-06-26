<template>
  <div class="search-result-container">
    <!-- 顶部搜索栏 -->
    <div class="search-bar-container">
      <el-input
          v-model="searchKeyword"
          placeholder="输入关键词搜索热点信息"
          @keyup.enter="handleSearch"
          size="large"
          clearable>
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <!-- 关键词概览 -->
    <div class="keyword-overview">
      <h2>关键词 "<span class="keyword">{{ searchKeyword }}</span>" 的统计结果</h2>

      <div class="stats-cards">
        <el-card class="stat-card">
          <div class="stat-title">相关数据量</div>
          <div class="stat-value">{{ formatNumber(totalCount) }}</div>
          <div class="stat-compare">
            <span>较昨日
              <el-tag :type="trend > 0 ? 'danger' : 'success'" size="small">
                {{ trend > 0 ? '↑' : '↓' }} {{ Math.abs(trend) }}%
              </el-tag>
            </span>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-title">情绪分布</div>
          <div class="sentiment-chart-wrapper">
            <SentimentChart :data="sentimentChartData" :height="150" />
          </div>
        </el-card>
        <el-card class="stat-card">
          <div class="stat-title">相关词云</div>
          <word-cloud style="height: 150px"/>
        </el-card>
      </div>
    </div>

    <!-- Tab栏 -->
    <div class="tab-container">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange">
        <el-tab-pane label="热门话题" name="topics">
          <div class="topic-list">
            <el-card
                v-for="topic in hotTopics"
                :key="topic.id"
                class="topic-card"
                shadow="hover">
              <div class="topic-content">
                <h3>{{ topic.title }}</h3>
                <p class="topic-desc">{{ topic.desc }}</p>
              </div>
                <div class="topic-footer">
                  <div class="topic-stats">
                    <span><el-icon><Clock /></el-icon> {{ topic.time }}</span>
                  </div>
                  <el-tag
                      :type="getSentimentLabel(topic.sentiment).type"
                      size="small">
                    {{ getSentimentText(topic.sentiment) }}
                  </el-tag>
                </div>

            </el-card>
          </div>
        </el-tab-pane>

        <el-tab-pane label="热门贴文" name="posts">
          <el-table :data="hotPosts" style="width: 100%">

            <el-table-column prop="author" label="来源" width="120" />
            <el-table-column label="内容">
              <template #default="{ row }">
                <div class="post-content">
                  <h4>{{ row.title }}</h4>
                  <p>{{ row.content }}</p>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="time" label="时间" width="120" />
          </el-table>
          <div class="pagination">
            <el-pagination
                v-model:current-page="postPage"
                :page-size="postPageSize"
                layout="prev, pager, next"
                :total="postTotal"
                @current-change="handlePostPageChange" />
          </div>
        </el-tab-pane>


        <el-tab-pane label="统计图" name="charts">
          <div class="chart-row">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <h3>热度趋势</h3>
                </div>
              </template>
              <div class="trend-chart" ref="trendChart"></div>
            </el-card>

            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <h3>情感变化</h3>
                </div>
              </template>
              <div class="sentiment-trend-chart" ref="sentimentTrendChart"></div>
            </el-card>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import {
  Search,
  Clock
} from '@element-plus/icons-vue'
import WordCloud from "@/components/WordCloud.vue";
import SentimentChart from "@/components/SentimentChart.vue";
import {useSentimentData } from "@/composables/useSentimentData.js";

const {
  positivePercent,
  negativePercent,
  neutralPercent,
  sentimentChartData,
  updateSentimentData
} = useSentimentData()

updateSentimentData({ positive: 65, neutral: 15, negative: 20 })  // 可用实际 API 数据更新

const getSentimentLabel = (score) => {
  if (score > 0.6) return { text: '积极', type: 'success' }
  if (score < 0.4) return { text: '消极', type: 'danger' }
  return { text: '中性', type: 'info' }
}

// 搜索关键词
const searchKeyword = ref('人工智能')
const activeTab = ref('topics')

// 关键词概览数据
const totalCount = ref(12543)
const trend = ref(12.5)

// 分页数据
const postPage = ref(1)
const postPageSize = ref(10)
const postTotal = ref(125)
const commentPage = ref(1)
const commentPageSize = ref(10)
const commentTotal = ref(87)

// 模拟热门话题数据
const hotTopics = ref([
  {
    id: 1,
    title: '人工智能在医疗领域的应用前景',
    desc: '多位专家探讨AI如何改变传统医疗模式，提高诊断准确率',
    time: '2025.06.15',
    sentiment: 0.8
  },
  {
    id: 2,
    title: 'AI绘画是否算真正的艺术创作',
    desc: '关于AI生成内容版权和艺术价值的激烈讨论',
    time: '2025.06.12',
    sentiment: 0.5
  },
  {
    id: 3,
    title: '自动驾驶技术最新突破',
    desc: '某公司宣布其自动驾驶系统达到L5级别',
    time: '2025.06.10',
    sentiment: 0.7
  }
])

// 模拟热门贴文数据
const hotPosts = ref([
  {
    id: 1,
    author: 'AI研究员',
    title: '深度学习模型压缩技术分享',
    content: '最近在模型压缩方面有一些新的发现，特别是关于知识蒸馏的应用...',
    time: '2025-06-15 14:30'
  },

])




// 趋势数据
const trendData = ref([
  ['1月', '2月', '3月', '4月', '5月', '6月'],
  [120, 200, 300, 150, 280, 420]
])

// 情感趋势数据
const sentimentTrendData = ref([
  ['1月', '2月', '3月', '4月', '5月', '6月'],
  [45, 52, 58, 65, 62, 70], // 正面
  [30, 28, 25, 20, 22, 15],  // 负面
  [25, 20, 17, 15, 16, 15]   // 中性
])

// 图表引用
const sentimentChart = ref(null)
//const wordCloudChart = ref(null)
const trendChart = ref(null)
const sentimentTrendChart = ref(null)

// 初始化图表
const initCharts = () => {

  // 热度趋势图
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
    series: [{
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
    }]
  })

  // 情感趋势图
  const sentimentTrend = echarts.init(sentimentTrendChart.value)
  sentimentTrend.setOption({
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['正面', '负面', '中性']
    },
    xAxis: {
      type: 'category',
      data: sentimentTrendData.value[0]
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '正面',
        type: 'line',
        data: sentimentTrendData.value[1],
        itemStyle: { color: '#67C23A' }
      },
      {
        name: '负面',
        type: 'line',
        data: sentimentTrendData.value[2],
        itemStyle: { color: '#F56C6C' }
      },
      {
        name: '中性',
        type: 'line',
        data: sentimentTrendData.value[3],
        itemStyle: { color: '#909399' }
      }
    ]
  })
}

// 处理搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    // 实际项目中这里应该是API调用
    console.log('搜索关键词:', searchKeyword.value)
    refreshData()
  }
}

// 刷新数据
const refreshData = () => {
  // 模拟API请求后更新数据
  nextTick(() => {
    initCharts()
  })
}

// 分页变化
const handlePostPageChange = (val) => {
  postPage.value = val
  // 实际项目中这里应该是API调用
}

const handleCommentPageChange = (val) => {
  commentPage.value = val
  // 实际项目中这里应该是API调用
}

// Tab切换
const handleTabChange = (tab) => {
  console.log('切换到标签:', tab.props.name)
}

// 格式化数字
const formatNumber = (num) => {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",")
}

// 获取情绪文本
const getSentimentText = (score) => {
  if (score > 0.6) return '积极'
  if (score < 0.4) return '消极'
  return '中性'
}

// 初始化
onMounted(() => {
  initCharts()
})

// 响应式调整
window.addEventListener('resize', function() {
  if (sentimentChart.value) echarts.getInstanceByDom(sentimentChart.value)?.resize()
  //if (wordCloudChart.value) echarts.getInstanceByDom(wordCloudChart.value)?.resize()
  if (trendChart.value) echarts.getInstanceByDom(trendChart.value)?.resize()
  if (sentimentTrendChart.value) echarts.getInstanceByDom(sentimentTrendChart.value)?.resize()
})
</script>

<style scoped>
.search-result-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.search-bar-container {
  margin:0 auto ;
  display: block;
  text-align: center;
}

.search-bar-container .el-input {
  width: 600px;
  margin: 0 auto 30px;
  display: block;
}

.keyword-overview {
  margin-bottom: 30px;
}

.keyword-overview h2 {
  text-align: center;
  margin-bottom: 20px;
}

.keyword {
  color: #409EFF;
  font-weight: bold;
}

.stats-cards {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  text-align: center;
}

.stat-title {
  font-size: 16px;
  color: #606266;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #1a1a1a;
  margin-bottom: 5px;
}

.stat-compare {
  font-size: 12px;
  color: #909399;
}

.tab-container {
  background-color: #fff;
  border-radius: 4px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.topic-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 15px;
}

.topic-card {
  transition: all 0.3s;
  display: flex;
  flex-direction: column;
  height: 170px;
}

.topic-card:hover {
  transform: translateY(-3px);
}

.topic-content h3 {

  margin: 0 0 10px 0;
  font-size: 16px;
}

.topic-content {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 120px;
}

.topic-desc {
  flex-grow: 1;
  overflow: hidden;
  margin-bottom:  10px ;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
}

.topic-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto; /* 将footer "压" 到底部 */
  font-size: 14px;
  color: #999;
}

.topic-stats {
  font-size: 12px;
  color: #909399;
}

.topic-stats span {
  margin-right: 10px;
}

.post-content h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
}

.post-content p {
  margin: 0;
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
}

.chart-row {
  display: flex;
  gap: 20px;
}

.chart-card {
  flex: 1;
}

.trend-chart, .sentiment-trend-chart {
  height: 300px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

</style>