import { ref } from 'vue'
import NewsService from "@/api/news.js";

export function useHotSearchData() {

    const hotList = ref()
    const loading = ref(false)


    async function fetchNews() {
        loading.value = true;
        try {
            const data = await NewsService.getAllNews();
            console.log('获取数据成功:', data);
            console.log('',hotList.value);
            hotList.value=data.slice(-10).reverse();
            console.log('hotList:',hotList.value);
            console.log('data',data);
        } catch (err) {
            console.error('完整错误详情:', err);
        }finally {
            loading.value=false;
        }
    }


    /**
     * 获取排名样式类
     */
    const getRankClass = (rank) => {
        if (rank <= 3) return `rank-${rank}`
        return ''
    }

    return {
        hotList,
        fetchNews,
        getRankClass,
    }
}