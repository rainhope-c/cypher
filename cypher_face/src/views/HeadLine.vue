<template>
  <div class="hot-search-container">
    <!-- 热搜标题区 -->
    <div class="hot-search-header">
      <h2>热搜榜</h2>
      <div class="header-actions">
        <span class="update-time">更新时间: {{ currentTime }}</span>
        <el-button size="small" type="text" @click="refresh">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
    </div>

    <!-- 热搜列表 -->
    <div class="hot-search-list">
      <div
          class="hot-item"
          v-for="(item, index) in hotList"
          :key="item.id"
          @click="viewDetail(item)"
      >
        <div class="rank" :class="getRankClass(index + 1)">
          {{ index + 1 }}
        </div>
        <div class="content">
          <div class="title-line">
            <span class="title">{{ item.title }}</span>
            <el-tag v-if="item.tag" size="small" :type="item.tagType">{{ item.tag }}</el-tag>
          </div>
          <p class="desc">{{ item.desc }}</p>
          <div class="stats">
            <span class="heat">{{ formatHeat(item.heat) }} 热度</span>
            <span class="divider">·</span>
            <span class="count">{{ item.count }} 讨论</span>
          </div>
        </div>
        <div class="trend" :class="getTrendClass(item.trend)">
          <el-icon v-if="item.trend === 'up'"><Top /></el-icon>
          <el-icon v-else-if="item.trend === 'down'"><Bottom /></el-icon>
          <span v-else>—</span>
        </div>
      </div>
    </div>

    <!-- 查看更多 -->
    <div class="view-more">
      <el-button type="text" @click="loadMore">查看更多热搜话题</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh, Top, Bottom } from '@element-plus/icons-vue'

// 模拟热搜数据
const hotList = ref([
  {
    id: 1,
    title: 'Vue 3.4 正式发布，性能提升显著',
    desc: 'Vue 3.4 "🏀 Slam Dunk" 版本带来了多项性能改进和新特性',
    heat: 4523567,
    count: 3245,
    tag: '科技',
    tagType: '',
    trend: 'up'
  },
  {
    id: 2,
    title: '2025年互联网行业趋势预测报告',
    desc: '多位行业专家分析未来一年互联网行业可能的发展方向',
    heat: 3892154,
    count: 2876,
    tag: '商业',
    tagType: 'success',
    trend: 'up'
  },
  {
    id: 3,
    title: '新质生产力发展白皮书正式发布',
    desc: '国家发改委发布最新产业发展指导文件，聚焦高质量发展',
    heat: 3567892,
    count: 2453,
    tag: '政策',
    tagType: 'warning',
    trend: 'new'
  },
  {
    id: 4,
    title: 'TypeScript 5.0 新特性全面解析',
    desc: '微软TypeScript团队详细解读5.0版本的核心改进',
    heat: 2984231,
    count: 1876,
    tag: '技术',
    tagType: '',
    trend: 'down'
  },
  {
    id: 5,
    title: '人工智能伦理问题引发全球热议',
    desc: '各国专家讨论AI发展中的伦理边界和监管框架',
    heat: 2678456,
    count: 1654,
    tag: '社会',
    tagType: 'danger',
    trend: 'up'
  },
  {
    id: 6,
    title: 'WebAssembly 2.0 草案公布',
    desc: 'W3C公布WebAssembly新版本草案，性能再提升',
    heat: 2456789,
    count: 1432,
    tag: '技术',
    tagType: '',
    trend: 'up'
  },
  {
    id: 7,
    title: '全国两会召开，聚焦数字经济',
    desc: '2025年全国两会正式开幕，数字经济成为热议话题',
    heat: 2345678,
    count: 1321,
    tag: '政治',
    tagType: 'info',
    trend: 'new'
  },
  {
    id: 8,
    title: '新一代国产操作系统发布',
    desc: '国内科技企业联合推出自主可控操作系统',
    heat: 2234567,
    count: 1243,
    tag: '科技',
    tagType: '',
    trend: 'up'
  }
])

const currentTime = ref('')

// 格式化热度数字
const formatHeat = (heat) => {
  if (heat >= 10000) {
    return (heat / 10000).toFixed(1) + '万'
  }
  return heat
}

// 获取排名样式
const getRankClass = (rank) => {
  if (rank <= 3) return `rank-${rank}`
  return ''
}

// 获取趋势样式
const getTrendClass = (trend) => {
  if (trend === 'up') return 'trend-up'
  if (trend === 'down') return 'trend-down'
  if (trend === 'new') return 'trend-new'
  return ''
}

// 查看详情
const viewDetail = (item) => {
  console.log('查看热搜详情:', item)
  // 实际项目中这里应该是路由跳转
  // router.push(`/hot/${item.id}`)
}

// 刷新数据
const refresh = () => {
  console.log('刷新热搜数据')
  // 实际项目中这里应该是API调用
  updateTime()
}

// 加载更多
const loadMore = () => {
  console.log('加载更多热搜')
}

// 更新时间
const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString([], {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

onMounted(() => {
  updateTime()
  // 每分钟更新时间
  setInterval(updateTime, 60000)
})
</script>

<style scoped>
.hot-search-container {
  width: 800px;
  margin: 0 auto;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  padding: 24px;
}

.hot-search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f6f6f6;
}

.hot-search-header h2 {
  margin: 0;
  font-size: 22px;
  color: #1a1a1a;
}

.header-actions {
  display: flex;
  align-items: center;
}

.update-time {
  font-size: 14px;
  color: #8590a6;
  margin-right: 16px;
}

.hot-search-list {
  margin-bottom: 16px;
}

.hot-item {
  display: flex;
  padding: 16px 0;
  border-bottom: 1px solid #f6f6f6;
  cursor: pointer;
  transition: background-color 0.2s;
}

.hot-item:hover {
  background-color: #fafafa;
}

.rank {
  width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  margin-right: 16px;
  font-size: 16px;
  font-weight: 600;
  color: #8590a6;
}

.rank.rank-1 {
  color: #ff2d51;
  background-color: #fff0f3;
  border-radius: 4px;
}

.rank.rank-2 {
  color: #ff6b81;
  background-color: #fff5f6;
  border-radius: 4px;
}

.rank.rank-3 {
  color: #ff8c69;
  background-color: #fff8f5;
  border-radius: 4px;
}

.content {
  flex: 1;
}

.title-line {
  display: flex;
  align-items: center;
  margin-bottom: 6px;
}

.title {
  font-size: 18px;
  font-weight: 500;
  color: #1a1a1a;
  margin-right: 10px;
}

.desc {
  font-size: 14px;
  color: #646464;
  margin: 8px 0;
  line-height: 1.5;
}

.stats {
  font-size: 13px;
  color: #8590a6;
  display: flex;
  align-items: center;
}

.divider {
  margin: 0 8px;
}

.trend {
  width: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.trend-up {
  color: #f56c6c;
}

.trend-down {
  color: #67c23a;
}

.trend-new {
  color: #409eff;
}

.view-more {
  text-align: center;
  padding-top: 16px;
}

/* 标签样式调整 */
.el-tag {
  height: 24px;
  line-height: 22px;
  font-size: 12px;
}
</style>