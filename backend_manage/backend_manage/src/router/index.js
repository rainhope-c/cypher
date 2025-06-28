// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import HotspotManagement from '../views/HotspotManagement.vue'

const routes = [
    {
        path: '/hotspots',
        name: 'HotspotManagement',
        component: HotspotManagement
    }
    // 其他路由...
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router