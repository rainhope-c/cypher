import axios from 'axios';

const elasticSentimentApiClient = axios.create({
    baseURL: 'http://localhost:8081/api/elastic',
    timeout: 10000, // 延长超时时间
    headers: {
        'Content-Type': 'application/json',
    }
});

// 请求拦截器（增强日志）
elasticSentimentApiClient.interceptors.request.use(
    (config) => {
        console.debug(`[Elastic Request] ${config.method.toUpperCase()} ${config.url}`, {
            params: config.params,
            data: config.data,
        });
        return config;
    },
    (error) => {
        console.error('[Elastic Request Error]', error);
        return Promise.reject(error);
    }
);

// 响应拦截器（核心改进）
elasticSentimentApiClient.interceptors.response.use(
    (response) => {
        console.debug(`[Elastic Response ${response.status}] ${response.config.url}`, response.data);
        return response;
    },
    (error) => {
        const errorInfo = {
            message: error.message,
            config: error.config,
        };

        if (error.response) {
            errorInfo.status = error.response.status;
            errorInfo.data = error.response.data;
            console.error('[Elastic API Error]', errorInfo);

            switch (error.response.status) {
                case 400:
                    error.message = '请求参数错误';
                    break;
                case 404:
                    error.message = '接口地址错误或资源不存在';
                    break;
                case 500:
                    error.message = '服务器内部错误';
                    break;
                default:
                    error.message = `请求失败，状态码：${error.response.status}`;
            }
        } else if (error.request) {
            console.error('[Elastic No Response]', errorInfo);
            error.message = '网络连接异常，请检查网络';
        }

        return Promise.reject(error);
    }
);



const ElasticServiceforSentiment = {
    /**
     * 获取某个标签的情感分析统计数据
     * @param {string} tag - 要查询的标签
     * @returns {Promise<Object>} 情感统计数据
     */
    async getSentimentStatsByTag(tag) {
        if (!tag || typeof tag !== 'string' || tag.trim() === '') {
            throw new Error('必须提供有效的 tag 参数');
        }

        try {
            const response = await elasticSentimentApiClient.get('/sentimentStats', {
                params: { tag },
            });
            const raw = response.data || {}

            // 用默认值 0 补全
            return {
                positive: raw['正面'] ?? 0,
                negative: raw['负面'] ?? 0,
                neutral:  raw['中立'] ?? 0
            }

            return result; // 返回服务端响应数据
        } catch (error) {
            console.error('[getSentimentStatsByTag Failed]', error.message);
            throw new Error(`获取情感统计失败：${error.message}`);
        }
    },
};



export default ElasticServiceforSentiment;