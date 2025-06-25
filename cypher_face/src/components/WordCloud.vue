<script setup lang="ts">
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import{onMounted, ref} from "vue";

const wordCloudChart = ref(null)

const wordCloudData = ref([
  { value: 45, name: '人工智能' },
  { value: 38, name: '机器学习' },
  { value: 32, name: '深度学习' },
  { value: 28, name: '大数据' },
  { value: 25, name: '算法' },
  { value: 22, name: '神经网络' },
  { value: 20, name: '计算机视觉' },
  { value: 18, name: '自然语言处理' },
  { value: 15, name: '云计算' },
  { value: 12, name: '区块链' }
])

onMounted(() => {
  const wordcloud = echarts.init(wordCloudChart.value)
  wordcloud.setOption({
    series: [{
      type: 'wordCloud',
      gridSize: 10,
      sizeRange: [10, 60],
      rotationRange: [0, 0],
      shape: 'circle',
      textStyle: {
        color: () => '#' + Math.floor(Math.random() * 0xffffff).toString(16),
      },
      data: [
        { value: 45, name: '人工智能' },
        { value: 38, name: '机器学习' },
        { value: 32, name: '深度学习' },
        { value: 28, name: '大数据' },
        { value: 25, name: '算法' },
        { value: 22, name: '神经网络' },
        { value: 20, name: '计算机视觉' },
        { value: 18, name: '自然语言处理' },
        { value: 15, name: '云计算' },
        { value: 12, name: '区块链' }
      ],
    }]
  })
})
</script>

<template>
<div ref="wordCloudChart" style="height: 400px; width: 100%"></div>
</template>

<style scoped>

</style>