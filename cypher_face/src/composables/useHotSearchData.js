import { ref } from 'vue'
import NewsService from "@/api/news.js";

/**
 * 提供统一的热搜列表数据和管理方法
 */
export function useHotSearchData(initialData = [
    {
        desc: '中国新能源企业赴海外建厂，给当地带去就业机会，互利共赢提升供应链韧性。',
        from:"中国新闻网",
        keywords:["新能源","海外建厂","供应链"],
        sentiment:'正面',
        tag: '财经',
        time:"2025年06月29日13:03",
        title: '（活力中国调研行）中国新能源企业加速海外建厂 互利共赢提升供应链韧性',
        url:'https://www.chinanews.com.cn/cj/2025/06-29/10439919.shtml',
    },

]) {

    const hotList = ref(initialData)
    const loading = ref(false)


    async function fetchNews() {
        loading.value = true;
        try {
            const data = await NewsService.getAllNews();
            console.log('获取数据成功:', data);
            console.log('',hotList.value);
            hotList.value=data;
            console.log('hotList:',hotList.value);
            console.log('data',data);
        } catch (err) {
            console.error('完整错误详情:', err);
        }finally {
            loading.value=false;
        }
    }


    // 当前时间

    const currentTime = ref('')


    /**
     * 初始化热搜数据
     */
    const initHotList = () => {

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
        fetchNews,
        initHotList,
        updateHotList,
        appendHotList,
        updateTime,
        getRankClass,
        getTrendClass
    }
}