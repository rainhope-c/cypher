<script setup lang="ts">
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import{onMounted, ref,watch} from "vue";
import WordCloudService from '@/api/wordcloudvalue';

const wordCloudChart = ref(null)

const props = defineProps<{tag:string}>()

const wordCloudInstance = ref<echarts.EChartsType | null>(null)

const wordCloudData = ref([
  { value: 60, name: '人工智能' },
  { value: 52, name: '机器学习' },
  { value: 47, name: '深度学习' },
  { value: 43, name: '大数据' },
  { value: 40, name: '算法' },
  { value: 38, name: '数据挖掘' },
  { value: 36, name: '神经网络' },
  { value: 34, name: '自然语言处理' },
  { value: 33, name: '计算机视觉' },
  { value: 30, name: '模式识别' },
  { value: 28, name: '强化学习' },
  { value: 27, name: '迁移学习' },
  { value: 25, name: '联邦学习' },
  { value: 24, name: '自动驾驶' },
  { value: 23, name: '语音识别' },
  { value: 22, name: '智能推荐' },
  { value: 21, name: '图神经网络' },
  { value: 20, name: '机器翻译' },
  { value: 19, name: '云计算' },
  { value: 18, name: '边缘计算' },
  { value: 17, name: '区块链' },
  { value: 16, name: '物联网' },
  { value: 15, name: '数字孪生' },
  { value: 14, name: 'AIGC' },
  { value: 13, name: '图像生成' },
  { value: 12, name: 'Transformer' },
  { value: 11, name: 'BERT' },
  { value: 10, name: '自动化运维' },
  { value: 9, name: 'AI芯片' },
  { value: 8, name: '多模态学习' }
])

// ✅ 加载词云数据函数
const loadWordCloudData = async (tag: string) => {
  try {
    const data = await WordCloudService.getWordValue(tag)
    wordCloudData.value = data
    updateChart()
  } catch (error) {
    console.error('词云数据加载失败：', error)
  }
}

const updateChart = () => {
  if (!wordCloudChart.value) return

  if (!wordCloudInstance.value) {
    wordCloudInstance.value = echarts.init(wordCloudChart.value)
  }

  wordCloudInstance.value.setOption({
    series: [{
      type: 'wordCloud',
      gridSize: 15,
      sizeRange: [20, 60],
      rotationRange: [0, 0],
      shape: 'circle',
      textStyle: {
        color: () => '#' + Math.floor(Math.random() * 0xffffff).toString(16),
      },
      data: wordCloudData.value
    }]
  })
}

onMounted(() => {
  loadWordCloudData(props.tag)
})

watch(() => props.tag, (newTag) => {
  loadWordCloudData(newTag)
})
</script>

<template>
<div ref="wordCloudChart" style="width: 100%"></div>
</template>

<style scoped>

</style>