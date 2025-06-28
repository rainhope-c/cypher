import { ref } from 'vue'

/**
 * 提供统一的热搜列表数据和管理方法
 */
export function useHotSearchData(initialData = [
    {
        id: 1,
        title: 'Vue 3.4 正式发布，性能提升显著',
        desc: 'Vue 3.4 "🏀 Slam Dunk" 版本带来了多项性能改进和新特性',
        tag: '科技',
        tagType: '',
        trend: 'up'
    },

    // ...其他数据
]) {




    const hotList = ref(initialData)

    // 当前时间
    const currentTime = ref('')


    /**
     * 初始化热搜数据
     */
    const initHotList = (data) => {
        hotList.value = data.map(item => ({
            ...item,
            // 可以在这里添加默认值或数据转换
        }))
    }

    /**
     * 更新热搜数据
     */
    const updateHotList = (newData) => {
        hotList.value = newData
    }

    /**
     * 添加更多热搜项
     */
    const appendHotList = (additionalData) => {
        hotList.value = [...hotList.value, ...additionalData]
    }

    /**
     * 更新时间显示
     */
    const updateTime = () => {
        const now = new Date()
        currentTime.value = now.toLocaleTimeString([], {
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
        })
    }

    /**
     * 获取排名样式类
     */
    const getRankClass = (rank) => {
        if (rank <= 3) return `rank-${rank}`
        return ''
    }

    /**
     * 获取趋势样式类
     */
    const getTrendClass = (trend) => {
        if (trend === 'up') return 'trend-up'
        if (trend === 'down') return 'trend-down'
        if (trend === 'new') return 'trend-new'
        return ''
    }

    return {
        hotList,
        currentTime,
        initHotList,
        updateHotList,
        appendHotList,
        updateTime,
        getRankClass,
        getTrendClass
    }
}