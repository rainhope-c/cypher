import { createApp } from 'vue'
import App from './App.vue'
//路由

//Element UI
/// 完整引入Element Plus框架
import ElementPlus from 'element-plus';
/// 完整引入Element Plus框架的样式文件
import 'element-plus/dist/index.css';

//axios
import axios from "axios";

//echarts
import Echarts from 'vue-echarts'
import "echarts"

//Store 状态管理
import store from './store/index.js'

//路由管理
import router from "@/routers/index.js";

const app = createApp(App)
app.component('e-charts',Echarts).use(router).use(ElementPlus).use(store).mount('#app');

app.config.globalProperties.$http= axios