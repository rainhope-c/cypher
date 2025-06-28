<script setup lang="ts">
import { ref } from 'vue'
import axios from 'axios'

const loading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

const startCrawler = async () => {
  loading.value = true
  successMessage.value = ''
  errorMessage.value = ''

  try {
    // 使用 POST 或 GET 都可以，依你后端实际开发为准
    await axios.post('http://localhost:8080/api/start-crawler')
    successMessage.value = '数据库更新任务已启动'

    window.location.reload()

  } catch (error) {
    errorMessage.value = '启动失败: ' + (error.response?.data?.message || error.message)
  } finally {
    loading.value = false
  }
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