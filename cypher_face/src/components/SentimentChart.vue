<script setup lang="ts">
import { ref, watch, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import  {useSentimentData} from '@/composables/useSentimentData'

const {
  positivePercent,
  negativePercent,
  neutralPercent,
  sentimentChartData,
  updateSentimentData
} = useSentimentData()

const props = defineProps({
  data: {
    type: Array,
    required: true
  },
  showLegend: {
    type: Boolean,
    default: true
  },
  height: {
    type: Number,
    default: 250
  }
})

const chartRef = ref(null)

const initChart = () => {
  if (!chartRef.value) return
  const chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    tooltip: {
      trigger: 'item'
    },
    legend: props.showLegend ? {
      top: '0%',
      left: 'center',
      itemGap: 20
    } : undefined,
    series: [
      {
        name: '情感分布',
        type: 'pie',
        radius: ['40%', '65%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '18',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: props.data
      }
    ]
  })
}

watch(() => props.data, () => nextTick(() => initChart()), { deep: true })

onMounted(() => {
  initChart()
  window.addEventListener('resize', resizeChart)
})

const resizeChart = () => {
  if (chartRef.value) {
    echarts.getInstanceByDom(chartRef.value)?.resize()
  }
}
</script>

<template>
  <div class="sentiment-chart-wrapper" :style="{ height: height + 'px' }" ref="chartRef"></div>
</template>

<style scoped>
.sentiment-chart-wrapper {
  width: 100%;
}
</style>