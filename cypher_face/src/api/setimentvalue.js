import axios from 'axios'

const elasticSentimentApiClient = axios.create({
    baseURL: 'http://localhost:8080/api/elastic',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    }
})

// 请求拦截器
elasticSentimentApiClient.interceptors.request.use(
    (config) => {
        console.debug(`[Elastic Request] ${config.method.toUpperCase()} ${config.url}`, {
            params: config.params,
            data: config.data,
        })
        return config
    },
    (error) => {
        console.error('[Elastic Request Error]', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
elasticSentimentApiClient.interceptors.response.use(
    (response) => {
        console.debug(`[Elastic Response ${response.status}] ${response.config.url}`, response.data)
        return response
    },
    (error) => {
        const errorInfo = {
            message: error.message,
            config: error.config,
        }

        if (error.response) {
            errorInfo.status = error.response.status
            errorInfo.data = error.response.data
            console.error('[Elastic API Error]', errorInfo)

            switch (error.response.status) {
                case 400:
                    error.message = '请求参数错误'
                    break
                case 404:
                    error.message = '接口地址错误或资源不存在'
                    break
                case 500:
                    error.message = '服务器内部错误'
                    break
                default:
                    error.message = `请求失败，状态码：${error.response.status}`
            }
        } else if (error.request) {
            console.error('[Elastic No Response]', errorInfo)
            error.message = '网络连接异常，请检查网络'
        }

        return Promise.reject(error)
    }
)

// 工具函数：判断字符串是否有效
function isValidString(str) {
    return typeof str === 'string' && str.trim() !== ''
}

const ElasticServiceforSentiment = {
    /**
     * 获取情感统计（tag 和 keyword 二选一）
     * @param {Object} params
     * @param {string} [params.tag]
     * @param {string} [params.keyword]
     * @returns {Promise<Array<number>>} 返回数组格式：[正面, 负面, 中立]
     */
    async getSentimentStats(params = {}) {
        const tag = params.tag
        const keyword = params.keyword

        if (isValidString(tag) && isValidString(keyword)) {
            throw new Error('只能传 tag 或 keyword 中的一个，不能同时传')
        }

        if (!isValidString(tag) && !isValidString(keyword)) {
            throw new Error('必须传入有效的 tag 或 keyword 参数')
        }

        try {
            let response

            if (isValidString(tag)) {
                response = await elasticSentimentApiClient.get('/sentimentStats', {
                    params: { tag }
                })
            } else {
                response = await elasticSentimentApiClient.get('/sentimentStatsByKeyword', {
                    params: { keyword }
                })
            }

            const raw = response.data || {}

            const sentimentMap = {
                '正面': 0,
                '负面': 0,
                '中立': 0,
                ...raw
            }

            return [
                sentimentMap['正面'],
                sentimentMap['负面'],
                sentimentMap['中立']
            ]
        } catch (error) {
            console.error('[getSentimentStats Failed]', error.message)
            throw new Error(`获取情感统计失败：${error.message}`)
        }
    }
}

export default ElasticServiceforSentiment