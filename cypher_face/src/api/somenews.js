import axios from 'axios';

const elasticPartNewsClient = axios.create({
    baseURL: 'http://localhost:8080/api/elastic',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    }
});

// 请求拦截器
elasticPartNewsClient.interceptors.request.use(
    config => {
        console.debug(`[Request] ${config.method.toUpperCase()} ${config.url}`, {
            params: config.params,
            data: config.data
        });
        return config;
    },
    error => {
        console.error('[Request Error]', error);
        return Promise.reject(error);
    }
);

// 响应拦截器
elasticPartNewsClient.interceptors.response.use(
    response => {
        console.debug(`[Response ${response.status}] ${response.config.url}`, response.data);

        if (Array.isArray(response.data)) {
            response.data = normalizeNewsList(response.data);
        } else if (response.data) {
            response.data = normalizeNewsItem(response.data);
        }

        return response;
    },
    error => {
        const errorInfo = {
            message: error.message,
            config: error.config,
        };

        if (error.response) {
            errorInfo.status = error.response.status;
            errorInfo.data = error.response.data;
            console.error('[API Error]', errorInfo);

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
    }
);


// 标准化数据
function normalizeNewsItem(item) {
    return {
        title: item.title || '无标题',
        url: item.url || '#',
        time: item.time || '未知时间',
        from: item.from || '未知来源',
        desc: item.summary || '',
        keywords: Array.isArray(item.keywords) ? item.keywords : [],
        sentiment: item.sentiment || '中性',
        tag: item.tag || '未分类',
    }
}

function normalizeNewsList(data) {
    return data.map(item => normalizeNewsItem(item));
}

// 核心服务对象
const SomeNewsService = {
    /**
     * 获取新闻列表（支持 tag 或 keyword，二选一）
     * @param {Object} options
     * @param {string} [options.tag]
     * @param {string} [options.keyword]
     * @returns {Promise<Array>} 标准化后的新闻数组
     */
    async getSomeNews({ tag, keyword } = {}) {
        if (tag && keyword) {
            throw new Error('不能同时传 tag 和 keyword，请二选一。')
        }

        if (!tag && !keyword) {
            throw new Error('必须提供 tag 或 keyword 参数')
        }

        let path = ''
        let params = {}

        if (tag) {
            path = '/searchByTag'
            params = { tag }
        } else if (keyword) {
            path = '/searchByKeyword'
            params = { keyword }
        }

        try {
            const response = await elasticPartNewsClient.get(path, { params })
            return response.data
        } catch (error) {
            console.error('[getSomeNews Failed]', error)
            throw new Error(`获取新闻失败: ${error.message}`)
        }
    }
}

export default SomeNewsService