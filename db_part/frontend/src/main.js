import 'modern-css-reset/dist/reset.min.css'
import { createApp } from 'vue'
import App from './App.vue'
import NewsManager from '../../../cypher_face/src/views/NewsManager.vue'
import router from '@/router/index.js'
//添加ELement Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

const app = createApp(App)
app.component('NewsManager', NewsManager)
app.use(router)
app.use(ElementPlus)
app.mount('#app')