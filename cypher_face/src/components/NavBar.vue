<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import RefreshButton from "@/components/RefreshButton.vue";
import { ElMessageBox, ElMessage } from 'element-plus'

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
const ACCESS_CODE = 'cypher123'

const handleAccessRequest = async () => {
  try {
    const { value } = await ElMessageBox.prompt(
        '请输入管理员申请码，以进入后台管理系统',
        '身份验证',
        {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          inputPattern: /^.+$/,
          inputErrorMessage: '申请码不能为空'
        }
    )

    if (value === ACCESS_CODE) {
      ElMessage.success('验证成功，正在跳转...')
      router.push('/back')
    } else {
      ElMessage.error('申请码错误，请重试')
    }
  } catch (error) {
    console.log('取消或关闭验证框')
  }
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
      <RefreshButton />
      <el-button type="large" style="margin-left:10px;color: white;background: #0084ff"  @click="handleAccessRequest">
        管理员入口
      </el-button>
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
  width: 850px;
}

.nav-item {
  white-space: nowrap;
  padding: 6px 20px;
  cursor: pointer;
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