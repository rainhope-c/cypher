<script setup>

//更新定时器
import {onMounted} from "vue";
import { runDatabaseUpdate } from '@/api/updateData.js'

const startDailyUpdateChecker = () => {
  setInterval(async () => {
    const now = new Date()
    const hour = now.getHours()
    const minute = now.getMinutes()

    // 每天 2:00 - 2:01 容错范围
    if (hour === 2 && minute <= 1) {
      console.log('⏰ 检测到 2:00，自动更新任务开始...')
      const success = await runDatabaseUpdate()
      if (success) {
        console.log('✅ 自动更新成功')
      } else {
        console.error('❌ 自动执行失败')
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
    <RouterView></RouterView>
  </div>
</template>

<style>
.app {
  height: 800px;
}
</style>
