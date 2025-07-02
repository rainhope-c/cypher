<script setup lang="ts">
import * as echarts from 'echarts'
import 'echarts-wordcloud'
import{onMounted, ref,watch} from "vue";
import WordCloudService from '@/api/wordcloudvalue';

const wordCloudChart = ref(null)

const props = defineProps<{tag?: string,
  keyword?: string}>()

const wordCloudInstance = ref<echarts.EChartsType | null>(null)

const wordCloudData = ref([])

// ✅ 加载词云数据函数
const loadWordCloudData = async () => {
  try {
    const data = await WordCloudService.getWordValue({
      tag: props.tag,
      keyword: props.keyword
    })
    wordCloudData.value = data
    updateChart()
  } catch (error) {
    console.error('词云数据加载失败：', error)
  }
}

const getSizeRangeByContext = () => {
  if (props.keyword) {
    return [15,25] // 推荐词的权重一般比较接近
  }
  if (!props.tag || props.tag === '全部') {
    return [20, 60] // 全部常常数据多但权重小
  }
  return [20, 80] // 默认 tag 情况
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
      sizeRange: getSizeRangeByContext(),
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
  loadWordCloudData()
})

watch(() => [props.tag,props.keyword], () => {
  loadWordCloudData()
})
</script>

<template>
<div ref="wordCloudChart" style="width: 100%"></div>
</template>

<style scoped>

</style>