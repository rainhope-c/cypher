<template>
  <div class="search-result-container">
    <!-- 顶部搜索栏 -->
    <div class="search-bar-container">
      <div class="search-input-group">
      <el-input
          v-model="inputKeyword"
          placeholder="输入关键词搜索热点信息"
          size="large"
          clearable
          @keydown.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>

      <!--  添加搜索按钮 -->
      <el-button
          type="primary"
          size="large"
          class="search-button"
          @click="handleSearch">
        搜索
      </el-button>
      </div>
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
              <el-tag :type="trend > 0 ? 'danger' : trend < 0 ? 'success' : 'info'">
                {{ trend > 0 ? '↑' : trend < 0 ? '↓' : '→' }}
                {{ Math.abs(trend) || 0 }}%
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

      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import {
  Search,
  Clock
} from '@element-plus/icons-vue'
import WordCloud from "@/components/WordCloud.vue";
import SentimentChart from "@/components/SentimentChart.vue";
import { useSentimentData } from "@/composables/useSentimentData";
import { useHotContentData } from "@/composables/useHotContentData";

// 情感数据
const {
  positivePercent,
  negativePercent,
  neutralPercent,
  sentimentChartData,
  updateSentimentData
} = useSentimentData()

updateSentimentData({ positive: 65, neutral: 15, negative: 20 })

//搜索框输入
const inputKeyword = ref('人工智能')  //输入框实时值
const searchKeyword = ref('人工智能') //展示用关键词

// 热门内容数据
const {
  hotTopics,
  hotPosts,
  postPage,
  postPageSize,
  postTotal,
  commentPage,
  commentPageSize,
  commentTotal,
  updateHotTopics,
  appendHotTopics,
  updateHotPosts,
  appendHotPosts,
  updatePagination,
  getSentimentLabel,
  getSentimentText
} = useHotContentData()

const activeTab = ref('topics')

// 关键词概览数据
const totalCount = ref(12543)
const trend = ref(12.5)


// 处理搜索
const handleSearch = () => {
  const trimmed = inputKeyword.value.trim()

  if(!trimmed) return

  searchKeyword.value = inputKeyword.value

    // 实际项目中这里应该是API调用
   console.log('搜索关键词:', searchKeyword.value)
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

// 初始化
onMounted(() => {

})


</script>

<style scoped>
.search-result-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.search-bar-container {
  display: flex;
  justify-content: center;

}
.search-input-group{
  display: flex;
  align-items: center;
}

.search-bar-container .el-input {
  width: 250px;

}

.search-button {
  margin-left: 10px;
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

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.comment-user {
  flex: 1;
  margin-left: 10px;
}

.username {
  font-weight: bold;
}

.reply-to {
  font-size: 12px;
  color: #909399;
  margin-left: 5px;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  margin-bottom: 10px;
  line-height: 1.5;
}

.comment-footer {
  display: flex;
  justify-content: flex-end;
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