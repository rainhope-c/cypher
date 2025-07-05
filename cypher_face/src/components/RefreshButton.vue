<script setup>
import { ref } from 'vue'
import { runDatabaseUpdate } from '@/api/updateData.js'

// State refs
const loading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')
const showError = ref(false)
const showSuccess = ref(false)

// Button click handler
const startCrawler = async () => {
  loading.value = true

  // Reset all
  successMessage.value = ''
  errorMessage.value = ''
  showError.value = false
  showSuccess.value = false

  const success = await runDatabaseUpdate()

  if (success) {
    successMessage.value = '数据库更新任务已启动'
    showSuccess.value = true

    // 2分钟后自动隐藏成功提示
    setTimeout(() => {
      showSuccess.value = false
    }, 120000)

  } else {
    errorMessage.value = '启动失败，请检查网络或后端服务'
    showError.value = true

    // 2分钟后自动隐藏错误提示
    setTimeout(() => {
      showError.value = false
    }, 120000)
  }

  loading.value = false
}

// 手动关闭函数
const closeSuccess = () => {
  showSuccess.value = false
}
const closeError = () => {
  showError.value = false
}
</script>

<template>
  <!-- ✅ 成功弹窗 -->
  <transition name="fade">
    <div v-if="showSuccess" class="success-popup">
      <span class="close-btn" @click="closeSuccess">×</span>
      {{ successMessage }}
    </div>
  </transition>

  <!-- ✅ 错误弹窗 -->
  <transition name="fade">
    <div v-if="showError" class="error-popup">
      <span class="close-btn" @click="closeError">×</span>
      {{ errorMessage }}
    </div>
  </transition>

  <!-- ✅ 原样的按钮 -->
  <button @click="startCrawler" :disabled="loading">
    {{ loading ? '更新中...' : '数据库更新' }}
  </button>
</template>

<style scoped>
/* ✅ 保留按钮原样式 */
button {
  padding: 9.5px 19px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  white-space: nowrap;
}
button[disabled] {
  opacity: 0.6;
  cursor: not-allowed;
}

/* ✅ 弹窗通用样式（修改后：居中显示） */
.error-popup,
.success-popup {
  position: fixed;
  top: 10%;
  left: 50%;
  transform: translate(-50%, -50%);

  padding: 16px 40px;
  border-radius: 8px;
  color: white;
  z-index: 1000;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.25);
  max-width: 80%;
  text-align: center;
}

/* ✅ 错误弹窗灰底 */
.error-popup {
  background-color: #444;
}

/* ✅ 成功弹窗绿底 */
.success-popup {
  background-color: #2ecc71;
}

/* ✅ 淡入淡出动画 */
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.5s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}
/* ✅ 关闭按钮样式 */
.close-btn {
  position: absolute;
  top: 8px;
  right: 12px;
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
  color: white;
}
.close-btn:hover {
  opacity: 0.8;
}
</style>