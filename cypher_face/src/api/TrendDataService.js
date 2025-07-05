import axios from 'axios';

// 配置 axios 的基础 URL（根据您的后端服务地址调整）
const apiClient = axios.create({
    baseURL: 'http://localhost:8080', // 替换为您的后端服务地址
    timeout: 10000, // 请求超时时间
    headers: {
        'Content-Type': 'application/json',
    },
});

const TrendDataService = {
    /**
     * 获取最近 7 天的文档数量趋势数据
     * @param {string} tag - 分类标签，例如 '民生'
     * @returns {Promise} - 返回趋势数据
     */
    async getTrendData(tag) {
        try {
            const response = await apiClient.get('/api/elastic/getDocCountLast7DaysByTag', {
                params: { tag: tag || '全部' }, // 如果 tag 是 '全部'，传递空字符串
            });
            return response.data;
        } catch (error) {
            console.error('获取趋势数据失败:', error);
            throw error;
        }
    },
};

export default TrendDataService;