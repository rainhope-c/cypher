<script setup lang="ts">
import {onMounted,onUnmounted,ref} from "vue";

//控制显示提示
const  isTimeMessageVisible = ref(false)

// 时间段设置（单位：小时）
const startHour = 0
const startMinute = 0

const endHour = 23
const endMinute = 30

// 检查当前时间是否在目标时间范围内
const isInTimeRange = () => {
  const now = new Date()
  const currentMinutes = now.getHours() * 60 + now.getMinutes()
  const startMinutes = startHour * 60 + startMinute
  const endMinutes = endHour * 60 + endMinute

  return currentMinutes >= startMinutes && currentMinutes < endMinutes
}

// 更新 isTimeMessageVisible 状态
const checkTime = () => {
  const isInRange = isInTimeRange()
  isTimeMessageVisible.value = isInRange
}

// 每隔一段时间检查一次时间（如每30秒）
let timer: number | null = null

onMounted(() => {
  // 初次检查
  checkTime()

  // 每30秒检查一次
  timer = setInterval(() => {
    checkTime()
  }, 30 * 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<template>
  <div>
    <div v-if="isTimeMessageVisible" class="time-warning">
       现在是数据库更新时间（02:00 - 02:30），数据可能不准确。
    </div>
  </div>
</template>

<style scoped>
.time-warning {
  padding: 12px;
  margin-top: 20px;
  background-color: #fff3cd;
  color: #856404;
  border: 1px solid #ffeeba;
  border-radius: 4px;
  font-size: 16px;
}
</style>