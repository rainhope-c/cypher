import axios from 'axios';

const apiClient = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000, // 延长超时时间
    headers: {
        'Content-Type': 'application/json',
    }
});

// 请求拦截器（增强日志）
apiClient.interceptors.request.use(config => {
    console.debug(`[Request] ${config.method.toUpperCase()} ${config.url}`, {
        params: config.params,
        data: config.data
    });
    return config;
}, error => {
    console.error('[Request Error]', error);
    return Promise.reject(error);
});

// 响应拦截器（核心改进）
apiClient.interceptors.response.use(response => {
    console.debug(`[Response ${response.status}] ${response.config.url}`, response.data);

    // 标准化数据格式
    if (Array.isArray(response.data)) {
        response.data = normalizeNewsList(response.data);
    } else if (response.data) {
        response.data = normalizeNewsItem(response.data);
    }

    return response;
}, error => {
    const errorInfo = {
        message: error.message,
        config: error.config,
    };

    if (error.response) {
        errorInfo.status = error.response.status;
        errorInfo.data = error.response.data;
        console.error('[API Error]', errorInfo);

        // 转换常见错误状态码
        switch (error.response.status) {
            case 400:
                error.message = '请求参数错误';
                break;
            case 404:
                error.message = '资源不存在';
                break;
            case 500:
                error.message = '服务器内部错误';
                break;
        }
    } else if (error.request) {
        console.error('[No Response]', errorInfo);
        error.message = '网络连接异常，请检查网络';
    }

    return Promise.reject(error);
});

// 数据标准化函数
function normalizeNewsList(data) {
    return data.map(item => normalizeNewsItem(item));
}

function normalizeNewsItem(item) {
    return {
        // 处理MongoDB的ObjectId
        id: item._id?.$oid || item._id || item.id,
        date: item.date || '',
        title: item.title || '无标题',
        source: item.source || '未知来源',
        content: item.content || '',
        url: item.url || '#',
        // 格式化日期
        createdAt: item.createdAt ? formatDate(item.createdAt) : '未知时间'
    };
}

// 日期格式化辅助函数
function formatDate(dateString) {
    try {
        const date = new Date(dateString);
        return date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch (e) {
        console.warn('日期格式转换失败:', dateString);
        return dateString;
    }
}

const NewsService = {
    /**
     * 获取所有新闻（自动标准化数据）
     * @returns {Promise<Array>} 标准化后的新闻数组
     */
    async getAllNews() {
        try {
            const response = await apiClient.get('/news');
            return response.data;
        } catch (error) {
            console.error('[getAllNews Failed]', error);
            throw new Error(`获取新闻失败: ${error.message}`);
        }
    },

    /**
     * 创建新闻（带数据验证）
     * @param {Object} newsData
     * @returns {Promise<Object>} 创建成功的新闻数据
     */
    async createNews(newsData) {
        // 基础验证
        if (!newsData.title || newsData.title.trim().length < 5) {
            throw new Error('标题不能少于5个字符');
        }

        if (newsData.url && !isValidUrl(newsData.url)) {
            throw new Error('请输入有效的URL');
        }

        try {
            const response = await apiClient.post('/news', {
                ...newsData,
                date: newsData.date || new Date().toISOString().split('T')[0]
            });
            return response.data;
        } catch (error) {
            console.error('[createNews Failed]', error);
            throw new Error(`创建新闻失败: ${error.message}`);
        }
    },

    /**
     * 删除新闻
     * @param {string} id - 新闻ID
     * @returns {Promise<void>}
     */
    async deleteNews(id) {
        if (!id) throw new Error('需要提供新闻ID');

        try {
            await apiClient.delete(`/news/${id}`);
        } catch (error) {
            console.error('[deleteNews Failed]', error);
            throw new Error(`删除新闻失败: ${error.message}`);
        }
    }
};

// URL验证辅助函数
function isValidUrl(url) {
    try {
        new URL(url);
        return true;
    } catch {
        return false;
    }
}

export default NewsService;