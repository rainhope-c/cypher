import {createRouter, createWebHashHistory} from 'vue-router'

import NewsManager from "@/views/NewsManager.vue";

const routes =[
    {path:'/',component:NewsManager}
]

const router = createRouter({
    history:createWebHashHistory(),
        routes,
})

export default router