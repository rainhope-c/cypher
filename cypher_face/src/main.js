import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'


// 完整引入Element Plus框架
import ElementPlus from 'element-plus';
// 完整引入Element Plus框架的样式文件
import 'element-plus/dist/index.css';

createApp(App).use(ElementPlus).mount('#app');
