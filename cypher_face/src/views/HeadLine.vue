<template>
  <div class="hot-search-container">
    <!-- 热搜标题区 -->
    <div class="hot-search-header">
      <h2>学习强国头条</h2>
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
      <el-button type="text" @click="loadMore">查看更多学习强国头条</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { Refresh, Top, Bottom } from '@element-plus/icons-vue'
import { useHotSearchData } from '@/composables/useHotSearchData.js'

// 模拟热搜数据


const {
  hotList,
  currentTime,
  updateHotList,
  appendHotList,
  updateTime,
  getRankClass,
  getTrendClass
} = useHotSearchData()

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
  window.open('https://www.xuexi.cn/72ac54163d26d6677a80b8e21a776cfa/9a3668c13f6e303932b5e0e100fc248b.html', '_blank')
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