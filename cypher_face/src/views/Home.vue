<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import news3 from '@/assets/images/news3.png'
interface NewsItem {
  title: string
  content: string
  // 可以在这里添加图片字段，例如：
  image: any
}

const newsItems = ref<NewsItem[]>([
  {
    title: "科学家发现新型环保材料",
    content: "研究人员近日宣布发现一种可完全降解的新型环保材料，有望替代传统塑料。",
    image: news3
  },
  {
    title: "全球科技峰会即将召开",
    content: "2023全球科技峰会将于下月在旧金山举行，预计将有来自50个国家的代表参加。",
    image: news3
  },
  {
    title: "新能源汽车销量创新高",
    content: "最新统计数据显示，第三季度新能源汽车销量同比增长65%，创历史新高。",
    image: news3
  },
  {
    title: "人工智能助力医疗诊断",
    content: "最新研究表明，AI系统在某些疾病的早期诊断准确率已超过人类专家。",
    image: news3
  },
  {
    title: "太空旅游商业化迈出重要一步",
    content: "私营航天公司成功完成首次商业载人太空飞行，标志着太空旅游时代正式开启。",
    image: news3
  }
])

const currentIndex = ref(0)
let autoScrollInterval: number

// 计算显示的三个新闻项
const displayedItems = computed(() => {
  const prevIndex = (currentIndex.value - 1 + newsItems.value.length) % newsItems.value.length
  const nextIndex = (currentIndex.value + 1) % newsItems.value.length
  return [
    { item: newsItems.value[prevIndex], position: 'prev' },
    { item: newsItems.value[currentIndex.value], position: 'current' },
    { item: newsItems.value[nextIndex], position: 'next' }
  ]
})

const moveTicker = (direction: number) => {
  currentIndex.value = (currentIndex.value + direction + newsItems.value.length) % newsItems.value.length
  resetAutoScroll()
}

const resetAutoScroll = () => {
  clearInterval(autoScrollInterval)
  autoScrollInterval = window.setInterval(() => {
    moveTicker(1)
  }, 5000)
}

const goToIndex = (index: number) => {
  currentIndex.value = index
  resetAutoScroll()
}

onMounted(() => {
  resetAutoScroll()
})

onBeforeUnmount(() => {
  clearInterval(autoScrollInterval)
})
</script>

<template>
  <div class="ticker-wrapper">
    <div class="news-ticker">
      <div class="ticker-header">
        <div class="ticker-title">最新头条</div>
        <router-link to="/headline" href="#" class="ticker-more">更多 ></router-link>
      </div>
      <div class="ticker-container">
        <Transition name="fade-slide" mode="out-in">
        <div
            class="ticker-item"
            :key="currentIndex"
        >
          <img :src="newsItems[currentIndex].image" alt="新闻图片" class="news-image" />
          <h3>{{ newsItems[currentIndex].title }}</h3>
          <p>{{ newsItems[currentIndex].content }}</p>
        </div>
        </Transition>
      </div>
      <div class="ticker-indicators">
        <div
            v-for="(_, index) in newsItems"
            :key="index"
            class="indicator"
            :class="{ active: index === currentIndex }"
            @click="goToIndex(index)"
        ></div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 样式保持不变，与之前相同 */
.ticker-wrapper {
  max-width: 1000px;
  margin: 0 auto;
  padding: 0 40px;
}

.news-ticker {
  background-color: white;
  border-radius: 8px;
  box-shadow: none;
  padding: 20px;
  margin-bottom: 20px;
}

.ticker-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f2f7;
}

.ticker-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.ticker-more {
  font-size: 14px;
  color: #8590a6;
  text-decoration: none;
  transition: color 0.2s;
}

.ticker-more:hover {
  color: #0084ff;
}

.ticker-container {
  position: relative;
  height: 690px;
  overflow: hidden;
  padding: 0;
}

.ticker-item {
  position: absolute;
  width: 100%;
  transition: all 0.5s ease;
  padding: 12px 0;
}

.ticker-item.prev {
  transform: translateY(-690px);
  opacity: 0.5;
}

.ticker-item.current {
  transform: translateY(0);
  opacity: 1;
}

.ticker-item.next {
  transform: translateY(690px);
  opacity: 0.5;
}

.ticker-item h3 {
  font-size: 17px;
  margin-bottom: 10px;
  color: #1a1a1a;
}

.ticker-item p {
  font-size: 15px;
  color: #646464;
  line-height: 1.6;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s ease;
  position: absolute;
  width: 100%;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-30px);
}

.news-image {
  width: 100%;
  height: auto;
  object-fit: contain; /* 保证图片完整显示，不裁剪 */
  display: block;
  margin-bottom: 10px;
  border-radius: 8px;
}

.ticker-indicators {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 20px;
}

.indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #e4e6eb;
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator.active {
  background-color: #0084ff;
  width: 16px;
  border-radius: 4px;
}

.indicator:hover {
  background-color: #0084ff;
}

@media (max-width: 768px) {
  .ticker-wrapper {
    padding: 0 20px;
  }

  .ticker-container {
    height: 200px;
  }

  .ticker-item.prev {
    transform: translateY(-200px);
  }

  .ticker-item.next {
    transform: translateY(200px);
  }
}

</style>