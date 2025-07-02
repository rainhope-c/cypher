<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import ElasticServiceforSentiment from '@/api/setimentvalue.js' // 改成你真实路径

const props = defineProps({
  tag: String,
  keyword: String,
  height: {
    type: Number,
    default: 250
  },
  showLegend: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:sentiment'])

const chartRef = ref(null)
let chartInstance = null

const chartData = ref([
  { name: '正面', value: 0 },
  { name: '负面', value: 0 },
  { name: '中立', value: 0 }
])

const labelColors = {
  '正面': '#67C23A',
  '负面': '#F56C6C',
  '中立': '#909399'
}

// ✅ 拉取情感数据
const fetchSentimentData = async () => {
  try {
    const param = props.keyword ? { keyword: props.keyword } : { tag: props.tag }
    const result = await ElasticServiceforSentiment.getSentimentStats(param)

    // result like: [12,4,6]
    chartData.value = [
      { name: '正面', value: result[0], itemStyle: { color: labelColors['正面'] } },
      { name: '负面', value: result[1], itemStyle: { color: labelColors['负面'] } },
      { name: '中立', value: result[2], itemStyle: { color: labelColors['中立'] } }
    ]

    emit('update:sentiment',result)
    renderChart()
  } catch (err) {
    console.error('情感数据加载失败', err)
    chartData.value = []
    renderChart()
  }
}

const renderChart = () => {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  chartInstance.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: props.showLegend ? {
      top: '0%',
      left: 'center',
      itemGap: 20
    } : undefined,
    series: [{
      name: '情感分布',
      type: 'pie',
      radius: ['40%', '65%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderColor: '#fff',
        borderWidth: 2,
        borderRadius: 10
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 18,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: chartData.value
    }]
  })
}

const resizeChart = () => {
  chartInstance?.resize()
}

watch(() => [props.tag, props.keyword], () => {
  nextTick(() => {
    fetchSentimentData()
  })
})

onMounted(() => {
  fetchSentimentData()
  window.addEventListener('resize', resizeChart)
})
</script>

<template>
  <div class="sentiment-chart-wrapper" :style="{ height: height + 'px' }" ref="chartRef" />
</template>

<style scoped>
.sentiment-chart-wrapper {
  width: 100%;
}
</style>