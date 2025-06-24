//1.定义路由组件
import {createRouter,createWebHashHistory} from "vue-router";
import Home from "@/components/Home.vue";
import Search from "@/components/Search.vue"
import TimeLine from "@/components/TimeLine.vue";
import HeadLine from "@/components/HeadLine.vue";
import Analysis from "@/components/Analysis.vue";

//2.定义路由
const routes = [
    {path: '/',component:Home },
    {path: '/search', component:Search },
    {path:'/timeline',component: TimeLine},
    {path:'/headline',component: HeadLine},
    {path:'/analysis',component: Analysis},
]

//3.创建路由实例，传递‘routes’配置
const router = createRouter({
    history:createWebHashHistory(),
    routes,//'routes:routes'
})

export default router