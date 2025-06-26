import { ref } from 'vue'

/**
 * 提供统一的情感分析相关数据和更新方法
 */
export function useSentimentData(initialData = {
    positive: 65,
    neutral: 15,
    negative: 20
}) {
    // 原始百分比数据
    const positivePercent = ref(initialData.positive)
    const negativePercent = ref(initialData.negative)
    const neutralPercent = ref(initialData.neutral)

    // 图表展示数据结构
    const sentimentChartData = ref([
        {
            value: positivePercent.value,
            name: '正面',
            itemStyle: { color: '#67C23A' }
        },
        {
            value: negativePercent.value,
            name: '负面',
            itemStyle: { color: '#F56C6C' }
        },
        {
            value: neutralPercent.value,
            name: '中性',
            itemStyle: { color: '#909399' }
        }
    ])

    /**
     * 更新数据时调用，保持图表与原始数值同步
     */
    const updateSentimentData = ({ positive, negative, neutral }) => {
        positivePercent.value = positive
        negativePercent.value = negative
        neutralPercent.value = neutral

        sentimentChartData.value = [
            {
                value: positivePercent.value,
                name: '正面',
                itemStyle: { color: '#67C23A' }
            },
            {
                value: negativePercent.value,
                name: '负面',
                itemStyle: { color: '#F56C6C' }
            },
            {
                value: neutralPercent.value,
                name: '中性',
                itemStyle: { color: '#909399' }
            }
        ]
    }

    return {
        positivePercent,
        negativePercent,
        neutralPercent,
        sentimentChartData,
        updateSentimentData
    }
}