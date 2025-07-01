import 'modern-css-reset/dist/reset.min.css'
import { createApp } from 'vue'
import App from './App.vue'
import NewsManager from './views/NewsManager.vue'
import router from '@/router/index.js'

const app = createApp(App)
app.component('NewsManager', NewsManager)
app.use(router)
app.mount('#app')