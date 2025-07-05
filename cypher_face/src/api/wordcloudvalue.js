import axios from "axios"

const WordcloudClient = axios.create({
    baseURL: 'http://localhost:8080/api/elastic',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    }
})

WordcloudClient.interceptors.request.use(config => {
    console.debug(`[Request] ${config.method.toUpperCase()} ${config.url}`, {
        params: config.params,
        data: config.data
    });
    return config;
}, error => {
    console.error('[Request Error]', error);
    return Promise.reject(error);
});

WordcloudClient.interceptors.response.use(response => {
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

function isAllTag(tag) {
    return !tag || tag.trim() === '' || tag === '全部'
}

const WordCloudService = {
    /**
     * 获取词云数据，自动根据 tag/keyword 选择对应接口
     * @param {Object} params - 可选对象参数
     * @param {string} [params.tag] - 标签参数，仅传1个
     * @param {string} [params.keyword] - 关键词参数，仅传1个
     * @returns {Promise<Array<{ name: string, value: number }>>}
     */
    async getWordValue({ tag, keyword } = {}) {
        try {
            let response
            let maxWords = 60

            if (keyword) {
                // 🔍 关键词推荐模式
                response = await WordcloudClient.get('/relatedKeywords', { params: { keyword } })
                maxWords = 15
            } else if (isAllTag(tag)) {
                // 📊 全部热点词
                response = await WordcloudClient.get('/allKeywordStats')
            } else if (tag) {
                // 📁 指定标签
                response = await WordcloudClient.get('/keywordStats', { params: { tag } })
            } else {
                throw new Error('请求参数缺失，必须提供 tag 或 keyword')
            }

            const rawData = response.data

            if (!rawData || typeof rawData !== 'object') {
                throw new Error('后端返回的词云数据格式不正确')
            }

            // 转换为 echarts 所需格式 { name, value }
            const transformed = Object.entries(rawData)
                .map(([key, value]) => ({ name: key, value }))
                .sort((a, b) => b.value - a.value)
                .slice(0, maxWords) // 最多前30个词

            return transformed
        } catch (error) {
            console.error('[getWordCloud Failed]', error)
            throw new Error(`获取词云失败: ${error.message}`)
        }
    }
}

export default WordCloudService