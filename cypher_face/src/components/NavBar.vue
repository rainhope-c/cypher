<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import RefreshButton from "@/components/RefreshButton.vue";

const router = useRouter()
const route = useRoute()

const currentRoute = computed(() => route.path)

const navItems = [
  { name: '首页', path: '/' },
  { name: '今日头条', path: '/headline' },
  { name: '话题分类分析', path: '/analysis' },
  {name:'关键词搜索',path:'/search'},
  {name:'时间轴梳理',path:'/timeline'}
]

const navigateTo = (path) => {
  router.push(path)
}
</script>

<template>
  <div class="nav-container">
    <div class="nav-items">

      <div class="nav-spacer"></div>
      <div
          v-for="(item, index) in navItems"
          :key="index"
          class="nav-item"
          :class="{ active: currentRoute === item.path }"
          @click="navigateTo(item.path)"
      >
        {{ item.name }}
      </div>
      <div class="nav-spacer-big"></div>
      <RefreshButton/>
    </div>
  </div>
</template>

<style scoped>
.nav-container {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 10px 20px;
}

.nav-items {
  display: flex;
  align-items: center;
}


.nav-spacer{
  width: 88px;
}
.nav-spacer-big{
  width: 700px;
}

.nav-item {
  padding: 8px 16px;
  cursor: pointer;
  border-radius: 4px;
  color: #333;
}

.nav-item.active {
  color: #4e6ef2;
  background-color: #f5f5f5;
}

.nav-item:hover {
  color: #4e6ef2;
}
</style>