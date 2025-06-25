<template>
  <div class="event-container">
    <!-- 事件列表页 -->
    <div v-if="!selectedEvent" class="event-list-page">
      <h2 class="page-title">热点事件时间轴</h2>
      <div class="category-filter">
        <el-radio-group v-model="activeCategory" @change="filterEvents">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button
              v-for="category in categories"
              :key="category.id"
              :label="category.id">
            {{ category.name }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="event-list">
        <el-card
            v-for="event in filteredEvents"
            :key="event.id"
            class="event-card"
            shadow="hover"
            @click="selectEvent(event)">
          <div class="event-header">
            <h3>{{ event.title }}</h3>
            <el-tag :type="getEventTagType(event.category)" size="small">
              {{ getCategoryName(event.category) }}
            </el-tag>
          </div>
          <p class="event-desc">{{ event.description }}</p>
          <div class="event-footer">
            <span class="time-range">
              <el-icon><Clock /></el-icon>
              {{ formatDate(event.startTime) }} 至 {{ formatDate(event.endTime) }}
            </span>
            <span class="heat">
              <el-icon><TrendCharts /></el-icon>
              峰值热度: {{ event.peakHeat }}万
            </span>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 事件详情页 -->
    <div v-else class="event-detail-page">
      <div class="detail-header">
        <el-button type="text" @click="backToList" class="back-btn">
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
        <h2>{{ selectedEvent.title }}</h2>
        <div class="event-tags">
          <el-tag :type="getEventTagType(selectedEvent.category)" size="medium">
            {{ getCategoryName(selectedEvent.category) }}
          </el-tag>
          <el-tag
              v-for="tag in selectedEvent.tags"
              :key="tag"
              type="info"
              size="small">
            {{ tag }}
          </el-tag>
        </div>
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
                :type="getTimelineNodeType(node.importance)"
                :hollow="index === selectedEvent.timeline.length - 1">
              <el-card shadow="hover">
                <h4>{{ node.title }}</h4>
                <p>{{ node.description }}</p>
                <div class="node-stats" v-if="node.stats">
                  <el-tag
                      v-for="stat in node.stats"
                      :key="stat.label"
                      size="small"
                      :type="stat.type">
                    {{ stat.label }}: {{ stat.value }}
                  </el-tag>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <!-- 情绪变化图 -->
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <h3>📊 情绪变化趋势</h3>
              <div class="chart-legend">
                <span><el-tag size="small" type="success">正面</el-tag></span>
                <span><el-tag size="small" type="danger">负面</el-tag></span>
                <span><el-tag size="small" type="info">中性</el-tag></span>
              </div>
            </div>
          </template>
          <div ref="sentimentChart" class="chart-container"></div>
        </el-card>

        <!-- 事件标签分析 -->
        <el-card class="tag-analysis-card">
          <template #header>
            <div class="card-header">
              <h3>📄 标签归类分析</h3>
            </div>
          </template>
          <div class="tag-categories">
            <div class="tag-category">
              <h4>话题分类</h4>
              <div class="tag-cloud">
                <el-tag
                    v-for="tag in selectedEvent.topicTags"
                    :key="'topic-'+tag.name"
                    :type="tag.type"
                    size="medium"
                    effect="dark">
                  {{ tag.name }}
                </el-tag>
              </div>
            </div>

            <div class="tag-category">
              <h4>传播平台</h4>
              <div class="platform-tags">
                <el-tag
                    v-for="platform in selectedEvent.platforms"
                    :key="'platform-'+platform.name"
                    :type="platform.type"
                    size="medium">
                  {{ platform.name }} ({{ platform.percent }}%)
                </el-tag>
              </div>
            </div>

            <div class="tag-category">
              <h4>热门城市</h4>
              <div class="city-tags">
                <el-tag
                    v-for="city in selectedEvent.cities"
                    :key="'city-'+city.name"
                    :type="city.type"
                    size="small">
                  {{ city.name }} ({{ city.heat }})
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import {
  Clock,
  TrendCharts,
  ArrowLeft
} from '@element-plus/icons-vue'

// 事件分类
const categories = ref([
  { id: 'ai', name: 'AI事件' },
  { id: 'celebrity', name: '明星事件' },
  { id: 'campus', name: '高校热点' },
  { id: 'politics', name: '时政要闻' },
  { id: 'tech', name: '科技动态' }
])

// 当前选中的分类
const activeCategory = ref('all')

// 模拟事件数据
const events = ref([
  {
    id: 'ai-2025-01',
    title: '某公司发布新一代AI助手引发伦理争议',
    description: '新一代AI助手因拟人化程度过高引发社会广泛讨论',
    category: 'ai',
    startTime: '2025-05-28',
    endTime: '2025-06-10',
    peakHeat: 4560,
    tags: ['人工智能', '伦理', '科技'],
    timeline: [
      {
        time: '2025-05-28',
        title: '产品发布会',
        description: '某公司召开全球发布会，展示新一代AI助手"灵犀"',
        importance: 'high',
        stats: [
          { label: '讨论量', value: '12万', type: '' },
          { label: '正面率', value: '78%', type: 'success' }
        ]
      },
      {
        time: '2025-05-30',
        title: '伦理争议爆发',
        description: '多位伦理学家质疑AI过度拟人化可能带来的社会问题',
        importance: 'high',
        stats: [
          { label: '讨论量', value: '56万', type: '' },
          { label: '负面率', value: '45%', type: 'danger' }
        ]
      },
      {
        time: '2025-06-02',
        title: '官方回应',
        description: '公司CEO出面回应质疑，承诺加强伦理审查',
        importance: 'normal',
        stats: [
          { label: '讨论量', value: '32万', type: '' },
          { label: '正面率', value: '62%', type: 'success' }
        ]
      },
      {
        time: '2025-06-05',
        title: '监管部门介入',
        description: '国家科技伦理委员会宣布将制定相关规范',
        importance: 'high'
      },
      {
        time: '2025-06-10',
        title: '事件逐渐平息',
        description: '舆论关注度下降，公司宣布成立AI伦理研究院',
        importance: 'normal'
      }
    ],
    topicTags: [
      { name: 'AI伦理', type: 'danger' },
      { name: '技术发展', type: '' },
      { name: '人机交互', type: 'info' }
    ],
    platforms: [
      { name: '微博', percent: 45, type: 'danger' },
      { name: '知乎', percent: 30, type: '' },
      { name: 'B站', percent: 15, type: 'info' }
    ],
    cities: [
      { name: '北京', heat: '12.5万', type: 'danger' },
      { name: '上海', heat: '9.8万', type: 'danger' },
      { name: '深圳', heat: '7.2万', type: 'warning' }
    ],
    sentimentData: [
      ['5/28', '5/29', '5/30', '5/31', '6/1', '6/2', '6/3', '6/4', '6/5', '6/6', '6/7', '6/8', '6/9', '6/10'],
      [78, 75, 45, 38, 42, 62, 65, 68, 60, 65, 70, 72, 75, 78], // 正面
      [12, 15, 45, 52, 48, 28, 25, 22, 30, 25, 20, 18, 15, 12], // 负面
      [10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10, 10]  // 中性
    ]
  },
  // 更多事件数据...
])

// 当前选中事件
const selectedEvent = ref(null)

// 图表引用
const sentimentChart = ref(null)

// 过滤后的事件列表
const filteredEvents = computed(() => {
  if (activeCategory.value === 'all') return events.value
  return events.value.filter(event => event.category === activeCategory.value)
})

// 选择事件
const selectEvent = (event) => {
  selectedEvent.value = event
  nextTick(() => {
    initSentimentChart()
  })
}

// 返回列表
const backToList = () => {
  selectedEvent.value = null
}

// 初始化情绪变化图表
const initSentimentChart = () => {
  if (!selectedEvent.value) return

  const chart = echarts.init(sentimentChart.value)
  chart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['正面', '负面', '中性']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: selectedEvent.value.sentimentData[0]
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '{value}%'
      }
    },
    series: [
      {
        name: '正面',
        type: 'line',
        stack: 'total',
        areaStyle: {
          color: '#e1f3d8'
        },
        lineStyle: {
          color: '#67c23a',
          width: 2
        },
        itemStyle: {
          color: '#67c23a'
        },
        data: selectedEvent.value.sentimentData[1]
      },
      {
        name: '负面',
        type: 'line',
        stack: 'total',
        areaStyle: {
          color: '#fde2e2'
        },
        lineStyle: {
          color: '#f56c6c',
          width: 2
        },
        itemStyle: {
          color: '#f56c6c'
        },
        data: selectedEvent.value.sentimentData[2]
      },
      {
        name: '中性',
        type: 'line',
        stack: 'total',
        areaStyle: {
          color: '#f2f6fc'
        },
        lineStyle: {
          color: '#909399',
          width: 2
        },
        itemStyle: {
          color: '#909399'
        },
        data: selectedEvent.value.sentimentData[3]
      }
    ]
  })
}

// 获取分类名称
const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category ? category.name : '其他'
}

// 获取事件标签类型
const getEventTagType = (categoryId) => {
  switch(categoryId) {
    case 'ai': return 'success'
    case 'celebrity': return 'warning'
    case 'campus': return ''
    case 'politics': return 'danger'
    case 'tech': return 'info'
    default: return 'info'
  }
}

// 获取时间轴节点类型
const getTimelineNodeType = (importance) => {
  return importance === 'high' ? 'primary' : 'info'
}

// 格式化日期
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 格式化详细日期
const formatDetailDate = (dateStr) => {
  const date = new Date(dateStr)
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 周${weekdays[date.getDay()]}`
}

// 初始化
onMounted(() => {
  window.addEventListener('resize', function() {
    if (sentimentChart.value && selectedEvent.value) {
      echarts.getInstanceByDom(sentimentChart.value)?.resize()
    }
  })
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

.category-filter {
  margin-bottom: 20px;
  display: flex;
  justify-content: center;
}

.event-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.event-card {
  cursor: pointer;
  transition: all 0.3s;
}

.event-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.event-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.event-header h3 {
  margin: 0;
  font-size: 16px;
}

.event-desc {
  margin: 0 0 15px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.event-footer {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

.event-footer span {
  display: flex;
  align-items: center;
}

.event-footer .el-icon {
  margin-right: 5px;
}

/* 详情页样式 */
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

.event-tags {
  text-align: center;
  margin-top: 10px;
}

.event-tags .el-tag {
  margin: 0 5px;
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

.node-stats {
  margin-top: 10px;
}

.node-stats .el-tag {
  margin-right: 8px;
}

.chart-card .chart-container {
  height: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-legend {
  display: flex;
  gap: 10px;
}

.tag-analysis-card .tag-categories {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.tag-category h4 {
  margin: 0 0 10px 0;
  font-size: 15px;
  color: #303133;
}

.tag-cloud, .platform-tags, .city-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.platform-tags .el-tag {
  min-width: 100px;
  text-align: center;
}

.city-tags .el-tag {
  min-width: 80px;
  text-align: center;
}
</style>