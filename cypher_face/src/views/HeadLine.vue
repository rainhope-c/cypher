<template>
  <div class="hot-search-container">
    <!-- 热搜标题区 -->
    <div class="hot-search-header">
      <h2>今日头条</h2>
      <div class="header-actions">
        <span class="update-time">最后更新时间: {{lastUpdateTime}}</span>
        <div class="display-controls">
          <el-tooltip content="减小字体" placement="top">
            <el-button size="small" circle @click="decreaseFontSize">
              <el-icon><Minus /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="重置字体" placement="top">
            <el-button size="small" circle @click="resetFontSize">
              <el-icon><Refresh /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="增大字体" placement="top">
            <el-button size="small" circle @click="increaseFontSize">
              <el-icon><Plus /></el-icon>
            </el-button>
          </el-tooltip>
          <el-divider direction="vertical" />
          <el-tooltip content="卡片视图" placement="top">
            <el-button
                size="small"
                :type="viewMode === 'card' ? 'primary' : ''"
                circle
                @click="changeViewMode('card')"
            >
              <el-icon><Grid /></el-icon>
            </el-button>
          </el-tooltip>
          <el-tooltip content="列表视图" placement="top">
            <el-button
                size="small"
                :type="viewMode === 'list' ? 'primary' : ''"
                circle
                @click="changeViewMode('list')"
            >
              <el-icon><Menu /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </div>

    <!-- 热搜列表 - 列表模式 -->
    <div class="hot-search-list" v-if="viewMode === 'list'" :style="{ fontSize: fontSize + 'px' }">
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
            <span class="desc">{{ item.time}}</span>
          </div>

        </div>
      </div>
    </div>

    <!-- 热搜卡片 - 卡片模式 -->
    <div class="hot-search-cards" v-else :style="{ fontSize: fontSize + 'px' }">
      <div class="cards-container">
        <el-card
            v-for="(item, index) in hotList"
            :key="item.id"
            class="hot-card"
            :class="getRankClass(index + 1)"
            shadow="hover"
            @click="viewDetail(item)"
        >
          <div class="card-rank">{{ index + 1 }}</div>
          <div class="card-content">
            <div class="card-title">{{ item.title }}</div>
            <div class="card-time">{{ item.time }}</div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 查看更多 -->
    <div class="view-more">
      <el-button type="text" @click="loadMore">查看更多学习强国头条</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useHotSearchData } from '@/composables/useHotSearchData.js'
import { computed } from "vue"
import { useStore } from "vuex"
import { Minus, Plus, Refresh, Grid, Menu } from '@element-plus/icons-vue'

const store = useStore()
const lastUpdateTime = computed(() => store.getters.lastUpdateTime)
const {
  hotList,
  fetchNews,
  getRankClass
} = useHotSearchData()

// 视图模式：list(列表)或card(卡片)
const viewMode = ref('list')
// 基础字体大小
const baseFontSize = 14
const fontSize = ref(baseFontSize)

const viewDetail = (item) => {
  window.open(item.url)
}

const loadMore = () => {
  window.open("https://www.xuexi.cn/72ac54163d26d6677a80b8e21a776cfa/9a3668c13f6e303932b5e0e100fc248b.html")
}

// 切换视图模式
const changeViewMode = (mode) => {
  viewMode.value = mode
}

// 调整字体大小
const increaseFontSize = () => {
  if (fontSize.value < 18) {
    fontSize.value += 1
  }
}

const decreaseFontSize = () => {
  if (fontSize.value > 10) {
    fontSize.value -= 1
  }
}

const resetFontSize = () => {
  fontSize.value = baseFontSize
}


onMounted(async () => {
  await fetchNews()
})
</script>

<style scoped>
.hot-search-container {
  width: 1150px;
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
  gap: 10px;
}

.update-time {
  font-size: 14px;
  color: #8590a6;
  margin-right: 16px;
}

.display-controls {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* 列表视图样式 */
.hot-search-list {
  margin-bottom: 16px;
  transition: font-size 0.3s ease;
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
  display: flex;
  justify-content: space-between;
  flex-grow: 1;
}

.title-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  width:100%;
}

.title {
  font-size: 1.4em;
  font-weight: 600;
  color: #1a1a1a;
  margin-right: 12px;
  flex: 1 1 auto;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.desc {
  flex: 0 0 auto;
  font-size: 1em;
  color: #8590a6;
  margin-left: auto;
  white-space: nowrap;

}

/* 卡片视图样式 */
.hot-search-cards {
  transition: font-size 0.3s ease;
}

.cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.hot-card {
  position: relative;
  cursor: pointer;
  transition: transform 0.3s ease;
  height: 100px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 20px;
}

.hot-card:hover {
  transform: translateY(-5px);
}

.card-rank {
  position: absolute;
  top: -10px;
  left: -10px;
  width: 30px;
  height: 30px;
  background-color: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  color: #666;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
}

.hot-card.rank-1 .card-rank {
  background-color: #fff0f3;
  color: #ff2d51;
}

.hot-card.rank-2 .card-rank {
  background-color: #fff5f6;
  color: #ff6b81;
}

.hot-card.rank-3 .card-rank {
  background-color: #fff8f5;
  color: #ff8c69;
}

.card-content {
  padding: 15px;
  height:60px;
}

.card-title {
  font-size: 1.4em;
  font-weight: 500;
  color: #1a1a1a;
  margin-bottom: 8px;
  line-height: 1.4;
  height: 50px;
}

.card-time {
  font-size: 1em;
  color: #8590a6;
  margin-top: 20px;
}

/* 查看更多 */
.view-more {
  text-align: center;
  padding-top: 16px;
}
</style>