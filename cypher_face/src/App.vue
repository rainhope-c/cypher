<script setup>
//顶部导航栏
import NavBar from "@/components/NavBar.vue";
//数据库更新提示
import TimeNotification from "@/components/TimeNotification.vue";
//更新定时器
import {onMounted} from "vue";
import {useStore} from "vuex";
import axios from "axios";

const store = useStore()

const startDailyUpdateChecker = () => {
  setInterval(async () => {
    const now = new Date()
    const hour = now.getHours()
    const minute = now.getMinutes()

    // 每天 2:00 - 2:01 容错范围
    if (hour === 2 && minute <= 1) {
      try {
        await axios.post('http://localhost:8080/api/start_Spider')
        store.dispatch('updateLastUpdateTime')
        console.log('✅ 定时任务启动成功')
      } catch (err) {
        console.error('❌ 定时任务失败', err)
      }
    }
  }, 60 * 1000) // 每分钟检查一次
}

onMounted(() => {
  startDailyUpdateChecker()
})
</script>

<template>
  <div class="app">
    <TimeNotification/>
    <NavBar />
    <RouterView></RouterView>
  </div>
</template>

<style>
.app {
  min-height: 100vh;
}
</style>
