import axios from 'axios'

const timelineClient = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json',
    }
})

// 请求拦截器：日志增强
timelineClient.interceptors.request.use(
    config => {
        console.debug(`[Request] ${config.method.toUpperCase()} ${config.url}`, {
            params: config.params,
            data: config.data
        })
        return config
    },
    error => {
        console.error('[Request Error]', error)
        return Promise.reject(error)
    }
)

// 响应拦截器：统一处理并标准化
timelineClient.interceptors.response.use(
    response => {
        console.debug(`[Response ${response.status}] ${response.config.url}`, response.data)

        // 对 timelines 接口数据格式统一化
        if (Array.isArray(response.data)) {
            response.data = normalizeTimelineList(response.data)
        }

        return response
    },
    error => {
        const errorInfo = {
            message: error.message,
            config: error.config
        }

        if (error.response) {
            errorInfo.status = error.response.status
            errorInfo.data = error.response.data
            console.error('[API Error]', errorInfo)

            switch (error.response.status) {
                case 400:
                    error.message = '请求参数错误'
                    break
                case 404:
                    error.message = '资源不存在'
                    break
                case 500:
                    error.message = '服务器内部错误'
                    break
            }
        } else if (error.request) {
            console.error('[No Response]', errorInfo)
            error.message = '网络连接异常，请检查网络'
        }

        return Promise.reject(error)
    }
)

// 👉 标准化时间线列表
function normalizeTimelineList(data) {
    return data.map(item => normalizeTimelineItem(item))
}

// 👉 标准化单个时间线
function normalizeTimelineItem(item) {
    return {
        id: typeof item.id === 'object' && item.id.timestamp ? item.id.timestamp : item.id || 0,
        title: item.title || '未命名时间线',
        events: Array.isArray(item.events)
            ? item.events.map(ev => ({
                stage: ev.stage || '默认阶段',
                summary: ev.summary || '',
                time: formatDate(ev.time)
            }))
            : []
    }
}

// 时间格式化
function formatDate(dateString) {
    if (!dateString || typeof dateString !== 'string') return ''

    const simpleDateRegex = /^\d{4}-\d{2}-\d{2}$/ // 匹配 YYYY-MM-DD 格式
    const chineseDateRegex = /^(\d{4})年(\d{1,2})月(\d{1,2})日$/ // 匹配 2025年7月4日

    try {
        if (simpleDateRegex.test(dateString)) {
            // 直接格式化标准 ISO 日期
            const date = new Date(dateString)
            return date.toLocaleDateString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit'
            })
        }

        if (chineseDateRegex.test(dateString)) {
            // 解析中文年月日
            const match = dateString.match(chineseDateRegex)
            const year = parseInt(match[1])
            const month = parseInt(match[2]) - 1 // 注意：JS 中月份从 0 开始
            const day = parseInt(match[3])
            const date = new Date(year, month, day)

            return date.toLocaleDateString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit'
            })
        }

        // 对于格式不规范但仍可解析的，例如 2023/01/01 或 2023.01.01
        const forceDate = new Date(dateString)
        if (!isNaN(forceDate.getTime())) {
            return forceDate.toLocaleDateString('zh-CN', {
                year: 'numeric',
                month: '2-digit',
                day: '2-digit',
            })
        }

        // 对于明显不能转为日期的值（如“无具体时间”、“1950–1970年代”等），直接返回原值
        return dateString
    } catch (e) {
        console.warn('❗ 日期转换失败:', dateString)
        return dateString
    }
}

const TimelineService = {
    /**
     * 获取所有时间线数据
     * @returns {Promise<Array>} 标准化后的时间线数组
     */
    async getAllTimelines() {
        try {
            const response = await timelineClient.get('/timelines')
            return response.data
        } catch (error) {
            console.error('[getAllTimelines Failed]', error)
            throw new Error(`获取时间线失败：${error.message}`)
        }
    }
}

export default TimelineService