import { ref } from 'vue'
import NewsService from "@/api/news.js";
/**
 * 提供统一的热门内容和相关管理方法
 */
export function useHotContentData() {
    // 热门话题数据
    const hotTopics = ref([])

    // 热门贴文数据
    const hotPosts = ref([])

    const loading = ref(false)
    // 分页数据
    const postPage = ref(1)
    const postPageSize = ref(10)
    const postTotal = ref(125)
    const commentPage = ref(1)
    const commentPageSize = ref(10)
    const commentTotal = ref(87)

    /**
     * 更新热门话题数据
     */
    const updateHotTopics = (newTopics) => {
        hotTopics.value = newTopics
    }

    /**
     * 添加更多热门话题
     */
    const appendHotTopics = (additionalTopics) => {
        hotTopics.value = [...hotTopics.value, ...additionalTopics]
    }

    /**
     * 更新热门贴文数据
     */
    const updateHotPosts = (newPosts) => {
        hotTopics.value = newPosts
    }

    /**
     * 添加更多热门贴文
     */
    const appendHotPosts = (additionalPosts) => {
        hotTopics.value = [...hotPosts.value, ...additionalPosts]
    }

    /**
     * 更新分页信息
     */
    const updatePagination = ({
                                  page = postPage.value,
                                  pageSize = postPageSize.value,
                                  total = postTotal.value
                              } = {}) => {
        postPage.value = page
        postPageSize.value = pageSize
        postTotal.value = total
    }


    async function fetchNews() {
        loading.value = true;
        try {
            const data = await NewsService.getAllNews();
            console.log('获取数据成功:', data);
            hotTopics.value=data;
            console.log('hotList:',hotTopics.value);
            console.log('data',data);
        } catch (err) {
            console.error('完整错误详情:', err);
        }finally {
            loading.value=false;
        }
    }
    /**
     * 获取情绪标签
     */
    const getSentimentLabel = (score) => {

        if (score=="中立") return { text: '未知', type: 'info' }
        if (score=="正面") return { text: '积极', type: 'success' }
        if (score=="负面") return { text: '消极', type: 'danger' }
        return { text: '未知', type: 'info' }
    }

    /**
     * 获取情绪文本
     */
    const getSentimentText = (score) => {
        if (score=="正面") return '积极'
        if (score=="负面") return '消极'
        return '中性'
    }

    /**
     * 从API获取热门话题
     */
    const fetchHotTopics = async (keyword) => {
        try {
            const response = await fetch(`/api/topics?keyword=${keyword}`)
            const data = await response.json()
            updateHotTopics(data.topics)
            updatePagination({
                page: data.page,
                pageSize: data.pageSize,
                total: data.total
            })
        } catch (error) {
            console.error('获取热门话题失败:', error)
        }
    }



    return {
        hotTopics,
        hotPosts,
        postPage,
        postPageSize,
        postTotal,
        commentPage,
        commentPageSize,
        commentTotal,
        updateHotTopics,
        appendHotTopics,
        updateHotPosts,
        appendHotPosts,
        updatePagination,
        getSentimentLabel,
        getSentimentText,
        fetchHotTopics,
        fetchNews
    }
}