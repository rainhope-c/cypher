<script setup>
import { ref } from 'vue'
import { runDatabaseUpdate } from '@/utils/updateData'

const loading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

const startCrawler = async () => {
  loading.value = true
  successMessage.value = ''
  errorMessage.value = ''

  const success = await runDatabaseUpdate()

  if (success) {
    successMessage.value = '数据库更新任务已启动'

    // ✅ 1 秒后刷新页面（可省略）
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } else {
    errorMessage.value = '启动失败，请检查网络或后端服务'
  }

  loading.value = false
}
</script>

<template>
  <button @click="startCrawler" :disabled="loading">
    {{ loading ? '更新中...' : '数据库更新' }}
  </button>

  <p v-if="successMessage" style="color: green;">{{ successMessage }}</p>
  <p v-if="errorMessage" style="color: red;">{{ errorMessage }}</p>
</template>

<style scoped>
button {
  padding: 8px 16px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
button[disabled] {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>