import { ref } from 'vue'

/**
 * 提供统一的热门内容和相关管理方法
 */
export function useHotContentData() {
    // 热门话题数据
    const hotTopics = ref([
        {
            id: 1,
            title: '人工智能在医疗领域的应用前景',
            desc: '多位专家探讨AI如何改变传统医疗模式，提高诊断准确率',
            time: '2025.06.15',
            categoryType: "科技",
            sentiment: 0.8
        },
        {
            id: 2,
            title: 'AI绘画是否算真正的艺术创作',
            desc: '关于AI生成内容版权和艺术价值的激烈讨论',
            time: '2025.06.12',
            categoryType: "科技",
            sentiment: 0.5
        },
        {
            id: 3,
            title: '自动驾驶技术最新突破',
            desc: '某公司宣布其自动驾驶系统达到L5级别',
            time: '2025.06.10',
            categoryType: "科技",
            sentiment: 0.7
        },
        {
            id: 4,
            title: '量子计算研究新进展',
            desc: '我国科学家在量子纠错领域取得重大突破',
            time: '2025.06.08',
            categoryType: "科技",
            sentiment: 0.9
        },
        {
            id: 5,
            title: '元宇宙技术发展现状',
            desc: '分析当前元宇宙技术面临的挑战和机遇',
            time: '2025.06.05',
            categoryType: "科技",
            sentiment: 0.6
        }
    ])

    // 热门贴文数据
    const hotPosts = ref([
        {
            id: 1,
            author: 'AI研究员',
            title: '深度学习模型压缩技术分享',
            content: '最近在模型压缩方面有一些新的发现，特别是关于知识蒸馏的应用...',
            time: '2025-06-15 14:30'
        },
        {
            id: 2,
            author: '科技观察',
            title: '2025年AI芯片市场分析',
            content: '全球AI芯片市场预计将达到$1200亿规模，国产芯片占比提升...',
            time: '2025-06-14 09:15'
        }
    ])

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
        hotPosts.value = newPosts
    }

    /**
     * 添加更多热门贴文
     */
    const appendHotPosts = (additionalPosts) => {
        hotPosts.value = [...hotPosts.value, ...additionalPosts]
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

    /**
     * 获取情绪标签
     */
    const getSentimentLabel = (score) => {
        // 确保score是合法数字
        const num = Number(score)
        if (isNaN(num)) return { text: '未知', type: 'info' }

        if (num > 0.6) return { text: '积极', type: 'success' }
        if (num < 0.4) return { text: '消极', type: 'danger' }
        return { text: '中性', type: 'info' }
    }

    /**
     * 获取情绪文本
     */
    const getSentimentText = (score) => {
        if (score > 0.6) return '积极'
        if (score < 0.4) return '消极'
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
        fetchHotTopics
    }
}