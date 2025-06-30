import {createStore} from "vuex";

const savedTime = localStorage.getItem('lastUpdateTime')

//创建一个新的store 实例
export default createStore({
    state: {
        lastUpdateTime: savedTime || null // 全局更新时间
    },
    mutations: {
        setLastUpdateTime(state, payload) {
            state.lastUpdateTime = payload
            localStorage.setItem('lastUpdateTime',payload)
        }
    },
    actions: {
        updateLastUpdateTime({ commit }) {
            const now = new Date()
            const formatted = now.toLocaleString()
            commit('setLastUpdateTime', formatted)
        }
    },
    getters: {
        lastUpdateTime(state) {
            return state.lastUpdateTime
        }
    }
})