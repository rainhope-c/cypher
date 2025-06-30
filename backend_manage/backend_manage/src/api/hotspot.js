import axios from 'axios'

const API_BASE_URL = '/api'

export default {
    // 获取热点列表
    getHotspots(params) {
        return axios.get(`${API_BASE_URL}/hotspots`, { params })
    },

    // 创建热点
    createHotspot(data) {
        return axios.post(`${API_BASE_URL}/hotspots`, data)
    },

    // 更新热点
    updateHotspot(id, data) {
        return axios.put(`${API_BASE_URL}/hotspots/${id}`, data)
    },

    // 删除热点
    deleteHotspot(id) {
        return axios.delete(`${API_BASE_URL}/hotspots/${id}`)
    }
}