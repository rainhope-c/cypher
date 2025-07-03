//1.定义路由组件
import {createRouter,createWebHashHistory} from "vue-router";
import MainLayout from '@/layout/MainLayout.vue'
import EmptyLayout from '@/layout/EmptyLayout.vue'
import Home from "@/views/Home.vue";
import Search from "@/views/Search.vue"
import TimeLine from "@/views/TimeLine.vue";
import HeadLine from "@/views/HeadLine.vue";
import Analysis from "@/views/Analysis.vue";
import NewsManager from "@/views/NewsManager.vue";
//2.定义路由
const routes = [
    {path: '/',component: MainLayout,
        children :[    {path: '',component:Home },
            {path: '/search', component:Search},
            {path:'/timeline',component: TimeLine},
            {path:'/headline',component: HeadLine},
            {path:'/analysis',component: Analysis}]
    },
    {path: '/back',component: EmptyLayout,
    children:
        [{path: '',component: NewsManager,
        }]},
]

//3.创建路由实例，传递‘routes’配置
const router = createRouter({
    history:createWebHashHistory(),
    routes,//'routes:routes'
})

export default router