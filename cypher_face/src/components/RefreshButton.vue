<script setup lang="ts">
import { ref } from 'vue'
import {useStore} from "vuex";
import axios from 'axios'

const store = useStore()

const loading = ref(false)
const successMessage = ref('')
const errorMessage = ref('')

const startCrawler = async () => {
  loading.value = true
  successMessage.value = ''
  errorMessage.value = ''

  try {
    await axios.post('http://localhost:8080/api/start_Spider')

    store.dispatch('updateLastUpdateTime')

    successMessage.value = '数据库更新任务已完成'

    setTimeout(() => {
      window.location.reload()
    }, 1000)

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