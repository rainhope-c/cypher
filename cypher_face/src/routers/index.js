//1.定义路由组件
import {createRouter,createWebHashHistory} from "vue-router";
import Home from "@/views/Home.vue";
import Search from "@/views/Search.vue"
import TimeLine from "@/views/TimeLine.vue";
import HeadLine from "@/views/HeadLine.vue";
import Analysis from "@/views/Analysis.vue";
import Admin from "@/views/Admin.vue";

//2.定义路由
const routes = [
    {path:'/admin',component: Admin},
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