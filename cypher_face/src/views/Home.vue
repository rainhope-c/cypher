<template>
  <div class="news-container">
    <!-- 上方内容区 -->
    <div class="top-section">
      <!-- 滚动图片栏 -->
      <div class="ticker-wrapper">
        <div class="news-ticker">
          <div class="ticker-header">
            <div class="ticker-title">最新头条</div>
            <a href="#" class="ticker-more" @click.prevent="loadMoreto">更多 ></a>
          </div>
          <div class="ticker-container">
            <Transition name="fade-slide" mode="out-in">
              <div class="ticker-item" :key="currentIndex">
                <div class="image-container">
                  <img :src="newsItems[currentIndex].image" alt="新闻图片" class="news-image" />
                </div>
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

      <!-- 热搜榜 -->
      <div class="hot-search-section">
        <div class="hot-search-header">

          <span class="hot-search-title">热搜榜</span>
          <a href="#" class="ticker-more" @click.prevent="loadMore('全部')">更多 ></a>
        </div>

        <div class="hot-search-list">
          <div class="hot-search-item" v-for="(item, index) in hotList" :key="item.id">
            <span class="search-rank" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
            <a href="#" class="search-link">{{ item.title }}</a>
            <span class="search-hot" v-if="index < 3">热</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 分类热搜板块 -->
    <div class="category-section">
      <h2 class="section-title">分类热搜</h2>
      <div class="category-grid">
        <!-- 国际热搜 -->
        <div class="category-panel">
          <div class="category-header">
            <h3>财经热搜</h3>
            <a href="#" @click.prevent="loadMore('财经')">更多 ></a>
          </div>
          <div class="hot-list-content">
            <div class="hot-item" v-for="(item, index) in financeHotList.slice(-4).reverse()" :key="item.id">
              <span class="rank" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
              <a href="#" class="title">{{ item.title }}</a>
            </div>
          </div>
        </div>

        <!-- 娱乐热搜 -->
        <div class="category-panel">
          <div class="category-header">
            <h3>文娱热搜</h3>
            <a href="#" @click.prevent="loadMore('文娱')">更多 ></a>
          </div>
          <div class="hot-list-content">
            <div class="hot-item" v-for="(item, index) in entertainmentHotList.slice(-4).reverse()" :key="item.id">
              <span class="rank" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
              <a href="#" class="title">{{ item.title }}</a>
            </div>
          </div>
        </div>

        <!-- 科技热搜 -->
        <div class="category-panel">
          <div class="category-header">
            <h3>科技热搜</h3>
            <a href="#" @click.prevent="loadMore('科技')">更多 ></a>
          </div>
          <div class="hot-list-content">
            <div class="hot-item" v-for="(item, index) in techHotList.slice(-4).reverse()" :key="item.id">
              <span class="rank" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
              <a href="#" class="title">{{ item.title }}</a>
            </div>
          </div>
        </div>

        <!-- 民生热搜 -->
        <div class="category-panel">
          <div class="category-header">
            <h3>民生热搜</h3>
            <a href="#" @click.prevent="loadMore('民生')">更多 ></a>
          </div>
          <div class="hot-list-content">
            <div class="hot-item" v-for="(item, index) in civilHotList.slice(-4).reverse()" :key="item.id">
              <span class="rank" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
              <a href="#" class="title">{{ item.title }}</a>
            </div>
          </div>
        </div>
      </div>

    </div>

  </div>

</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import news3 from '@/assets/images/news3.png'
import { useHotSearchData } from '@/composables/useHotSearchData'
import {useHotContentData} from '@/composables/useHotContentData'
import SomeNewsService from '@/api/somenews'
import {useRouter} from "vue-router";

interface NewsItem {
  title: string
  content: string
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

// 使用热搜数据(仅包含右侧总热搜栏)
const { hotList, fetchNews:fetchHotSearchNews, getRankClass } = useHotSearchData()

const {fetchNews} =useHotContentData()

// 模拟分类热搜数据
const financeHotList = ref([]);
const entertainmentHotList = ref([]);
const techHotList = ref([]);
const civilHotList = ref([]);
const topicCache = ref({});

// 获取分类热搜数据
const fetchCategoryNews = async (category: string) => {
  if (!topicCache.value[category]) {
    const news = await SomeNewsService.getSomeNews({ tag: category });
    topicCache.value[category] = news || []; // 如果没有数据，返回空数组
  }
  return topicCache.value[category];
};

// 初始化分类热搜数据
const initCategoryHotLists = async () => {
  financeHotList.value = await fetchCategoryNews('财经');
  entertainmentHotList.value = await fetchCategoryNews('文娱');
  techHotList.value = await fetchCategoryNews('科技');
  civilHotList.value = await fetchCategoryNews('民生');
};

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

const loadMoreto = () => {
  window.open("https://www.xuexi.cn/72ac54163d26d6677a80b8e21a776cfa/9a3668c13f6e303932b5e0e100fc248b.html")
}

const router = useRouter();

const loadMore = (category ='全部') => {
  // 跳转到话题分析页面，并传递分类参数
  router.push({
    path: 'analysis', // 第二个页面的路由路径
    query: { category } // 通过 query 参数传递分类
  });
};

onMounted(async () => {
  resetAutoScroll()
  await fetchHotSearchNews();
  await initCategoryHotLists();
  fetchNews()
})

onBeforeUnmount(() => {
  clearInterval(autoScrollInterval)
})
</script>

<style scoped>
.news-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 上方内容区 */
.top-section {
  display: grid;
  grid-template-columns: 3fr 1fr;
  gap: 20px;
  margin-bottom: 30px;
}

/* 滚动图片栏样式 */
.news-ticker {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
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



.ticker-container {
  position: relative;
  height: 400px; /* 容器固定高度 */
  overflow: hidden;
}

.ticker-item {
  position: absolute;
  width: 100%;
  transition: all 0.5s ease;
}

/* 图片容器设置 - 固定高度，图片自适应 */
.image-container {
  width: 60%;
  height: 300px; /* 图片框固定高度 */
  margin: 10px auto 15px ;
  overflow: hidden;
  border-radius: 4px;
}

.news-image {
  width: 100%;
  height: 100%;
  object-fit: cover; /* 图片自适应，保持比例填充容器 */
  transition: transform 0.3s ease;
}

.news-image:hover {
  transform: scale(1.02);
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

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.4s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(30px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-30px);
}

/* 热搜榜样式 */
.hot-search-section {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 20px;
}

.hot-search-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  justify-content: space-between;
}

.icon-hot {
  display: inline-block;
  width: 18px;
  height: 18px;
  margin-right: 8px;
  background-color: #f1403c;
  color: white;
  font-size: 12px;
  line-height: 18px;
  text-align: center;
  border-radius: 2px;
}

.hot-search-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
}

.ticker-more {
  font-size: 14px;
  color: #8590a6;
  text-decoration: none;
  transition: color 0.2s;
  cursor: pointer;
}

.ticker-more:hover {
  color: #0084ff;
}

.hot-search-list {
  border-top: 1px solid #f0f2f7;
}

.hot-search-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f2f7;
}

.hot-search-item:last-child {
  border-bottom: none;
}

.search-rank {
  display: inline-block;
  width: 20px;
  height: 20px;
  line-height: 20px;
  text-align: center;
  margin-right: 10px;
  font-size: 14px;
  color: #8590a6;
}

.search-rank.rank-1 {
  color: #f1403c;
  font-weight: bold;
}

.search-rank.rank-2 {
  color: #f1403c;
  font-weight: bold;
}

.search-rank.rank-3 {
  color: #f1403c;
  font-weight: bold;
}

.search-link {
  flex: 1;
  font-size: 15px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s;
}

.search-link:hover {
  color: #175199;
}

.search-hot {
  display: inline-block;
  padding: 0 4px;
  font-size: 12px;
  color: #f1403c;
  border: 1px solid #f1403c;
  border-radius: 2px;
  margin-left: 8px;
}

/* 分类热搜板块 */
.category-section {
  margin-top: 30px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f2f7;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.category-panel {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 15px;
  max-width: 251px;
  height: 220px;
  display: flex;
  flex-direction: column;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
}

.category-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.category-header a {
  font-size: 14px;
  color: #8590a6;
  text-decoration: none;
  transition: color 0.2s;
  cursor: pointer;
}

.category-header a:hover {
  color: #0084ff;
}

.hot-list-content {
  border-top: 1px solid #f0f2f7;
  flex-grow: 1;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hot-item {
  display: flex;
  align-items: center;
  padding: 5px 0;
  border-bottom: 1px solid #f0f2f7;
  overflow: hidden;
}

.hot-item:last-child {
  border-bottom: none;
}

.rank {
  display: inline-block;
  width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  margin-right: 10px;
  font-size: 14px;
  color: #8590a6;
  flex-shrink: 0;
}

.rank.rank-1 {
  color: #f1403c;
  font-weight: bold;
}

.rank.rank-2 {
  color: #f1403c;
  font-weight: bold;
}

.rank.rank-3 {
  color: #f1403c;
  font-weight: bold;
}

.title {
  flex: 1;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.2s;
}

.title:hover {
  color: #175199;
}

@media (max-width: 768px) {
  .top-section {
    grid-template-columns: 1fr;
  }

  .ticker-container {
    height: 350px;
  }

  .image-container {
    height: 200px;
  }

  .category-grid {
    grid-template-columns: 1fr 1fr;
  }
}

/* 页脚样式 */
.site-footer {
  background-color: white;
  padding: 20px 0;
  border-top: 1px solid #f0f2f7;
}

.footer-container {
  width: 1000px;
  margin: 0 auto;
}

.footer-links {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

.footer-links a {
  padding: 0 12px;
  font-size: 13px;
  color: #8590a6;
  border-right: 1px solid #e7e7e7;
}

.footer-links a:last-child {
  border-right: none;
}

.footer-links a:hover {
  color: #175199;
}

.copyright {
  text-align: center;
  font-size: 12px;
  color: #8590a6;
}
</style>