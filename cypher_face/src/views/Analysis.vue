<template>
  <div class="topic-analysis-container">
    <!-- 左侧分类导航 -->
    <div class="category-nav">
      <div class="nav-header">
        <h3>话题分类</h3>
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
          <div class="tag">
          <el-tag size="small" :type="getTagType(category.count)">
            {{ category.count }}
          </el-tag>
          </div>
        </el-button>
      </div>
    </div>

    <!-- 右侧分析区域 -->
    <div class="analysis-content" ref="rightPanel">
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
          </div>
        </template>
        <word-cloud style="height: 300px" :tag="currentCategory?.name"/>
      </el-card>

      <!-- 情感分析 -->
      <div class="row">
        <el-card class="analysis-card half">
          <template #header>
            <div class="card-header">
              <h3>情感分布</h3>
            </div>
          </template>
          <SentimentChart :data="sentimentChartData" :height="250"/>
        </el-card>

        <el-card class="analysis-card half">
          <template #header>
            <div class="card-header">
              <h3>热度趋势</h3>
            </div>
          </template>
          <div ref="trendChart" class="chart-container" style="height: 250px;"></div>
        </el-card>
      </div>

      <!-- 内容 -->
      <el-card class="analysis-card">
        <template #header>
          <div class="card-header">
            <h3>{{ currentCategory?.name }}最新内容</h3>
<!--            <span class="total-count">共 {{ filteredTopics.length }} 条</span>-->
          </div>
        </template>

        <div class="hot-content-list">
          <div
              v-for="item in filteredTopics.slice(-10)"
              :key="item.id"
              class="content-item"
              @click="load(item)"
          >
            <div class="content-main">
              <div class="title-line">
                <h4>{{ item.title }}</h4>
                <el-tag
                    size="small"
                    effect="plain"
                    :type="getCategoryTagType(item.category)"
                >
                  {{ item.category }}
                </el-tag>
              </div>
              <p>{{ item.content }}</p>
              <div class="content-footer">
                <span class="time">{{ item.time }}</span>
                <el-tag
                    :type="getSentimentLabel(item.sentiment).type"
                    size="small"
                >
                  {{ getSentimentText(item.sentiment) }}
                </el-tag>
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
import { ref, onMounted, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import SentimentChart from "@/components/SentimentChart.vue";
import { useSentimentData } from "@/composables/useSentimentData.js";
import { useHotContentData } from "@/composables/useHotContentData.js";
import {useStore} from "vuex";
import ElasticServiceforSentiment from "@/api/setimentvalue.js";
import SomeNewsService from "@/api/somenews.js";

const store = useStore()
const lastUpdateTime = computed(() => store.getters.lastUpdateTime)

const rightPanel = ref(null)
// 使用 composable 函数
const { sentimentChartData, updateSentimentData } = useSentimentData()
const { hotTopics, getSentimentText, getSentimentLabel ,fetchNews} = useHotContentData()



// 分类数据（包含分类映射关系）
const categories = ref([
  { id: '全部', name: '全部', count: 0, type: '全部' },
  { id: '民生', name: '民生', count: 0, type: '民生' },
  { id: '时政', name: '时政', count: 0, type: '时政' },
  { id: '财经', name: '财经', count: 0, type: '财经' },
  { id: '科技', name: '科技', count: 0, type: '科技' },
  { id: '文娱', name: '文娱', count: 0, type: '文娱' },
  { id: '灾害', name: '灾害', count: 0, type: '灾害' },
  { id: '环保', name: '环保', count: 0, type: '环保' },
  { id: '军事', name: '军事', count: 0, type: '军事' }
])

const activeCategory = ref('全部')
const currentCategory = ref(null)
const topicCache = ref({})

// 分类标签颜色映射
const getCategoryTagType = (category) => {
  const typeMap = {
    '民生': 'success',
    '时政': 'warning',
    '财经': '',
    '科技': 'info',
    '文娱': '',
    '灾害': 'danger',
    '环保': 'success',
    '军事': 'danger'
  }
  return typeMap[category] || ''
}

// 格式化热门话题数据
const formattedHotTopics = computed(() => {
  return hotTopics.value.map(topic => ({
    id: topic.id,
    title: topic.title,
    content: topic.desc,
    author: topic.author || '系统话题',
    sentiment: topic.sentiment,
    time: topic.time,
    category: topic.tag || '未分类', // 确保有分类字段
    url:topic.url
  }))
})

// 筛选后的主题数据
const filteredTopics = computed(() => {
  if (activeCategory.value === '全部') {
    return formattedHotTopics.value
  }
  const currentType = categories.value.find(c => c.id === activeCategory.value)?.type
  return formattedHotTopics.value.filter(item => item.category === currentType)
})

// 初始化每个分类的总条数（通过情感分布统计 + hotTopics）
const initCategoryCounts = () => {
  categories.value.forEach(cat => {
    if (cat.id === '全部') {
      cat.count = hotTopics.value.length
    } else {
      const tag = cat.type
      cat.count = hotTopics.value.filter(topic => topic.tag === tag).length
    }
  })
}


const load = (item) =>{
  window.open(item.url)
}
// 趋势数据
const trendData = ref([
  ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
  [120, 200, 150, 80, 70, 110, 130]
])

// 图表引用
const trendChart = ref(null)

// 初始化图表
const initCharts = () => {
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
const changeCategory = async (categoryId) => {
  activeCategory.value = categoryId;
  currentCategory.value = categories.value.find(c => c.id === categoryId);

  const currentType = currentCategory.value?.type || '';

  // 👇 加载内容数据
  if (currentType === '全部') {
    // “全部”默认使用 fetchNews 中的数据（hotTopics 就是全部内容）
    await fetchNews()
  } else {
    if (!topicCache.value[currentType]) {
      const news = await SomeNewsService.getSomeNews(currentType)
      topicCache.value[currentType] = news
    }

    hotTopics.value = topicCache.value[currentType]
  }

  // 👇 加载对应情感数据
  const sentimentArray = await ElasticServiceforSentiment.getSentimentStatsByTag(currentType)
  updateSentimentData({
    positive: sentimentArray[0],
    negative: sentimentArray[1],
    neutral: sentimentArray[2]
  })

  refreshCharts()
  window.scrollTo(0,0)
  rightPanel.value.scrollTo(0,0)
}

// 刷新图表
const refreshCharts = () => {
  nextTick(() => {
    initCharts()
  })
}


// 获取标签类型
const getTagType = (count) => {
  if (count > 1000) return 'danger'
  if (count > 500) return 'warning'
  if (count > 200) return 'success'
  return 'info'
}

// 初始化
onMounted(async () => {
  await fetchNews()
  hotTopics.value = hotTopics.value
  await initCategoryCounts()
  currentCategory.value = categories.value.find(c => c.id === activeCategory.value)
  initCharts()

  // 初始化情感数据（默认分类类型）
  const defaultType = currentCategory.value?.type || ''
  const defaultSentiment = await ElasticServiceforSentiment.getSentimentStatsByTag(defaultType)
  updateSentimentData({
    positive: defaultSentiment[0],
    negative: defaultSentiment[1],
    neutral: defaultSentiment[2]
  })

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
  padding: 20px 15px;
  text-align: left;
  margin :0;
}

.tag{
  margin-left: 10px;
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
  justify-content: space-around;
  align-items: center;
}

.card-header h3 {
  margin: 0;
}

.total-count {
  font-size: 14px;
  color: #909399;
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
  cursor: pointer;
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

.title-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.content-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.time {
  display: flex;
  align-items: center;
  gap: 5px;
}

@media (max-width: 768px) {
  .topic-analysis-container {
    flex-direction: column;
    height: auto;
  }

  .category-nav {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid #e6e6e6;
  }

  .row {
    flex-direction: column;
  }
}

</style>