import {createRouter, createWebHashHistory} from 'vue-router'

import NewsManager from "../../../../cypher_face/src/views/NewsManager.vue";

const routes =[
    {path:'/',component:NewsManager}
]

const router = createRouter({
    history:createWebHashHistory(),
        routes,
})

export default router