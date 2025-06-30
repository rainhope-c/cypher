import { createApp } from 'vue';
import App from './App.vue';
import axios from 'axios';

const app = createApp(App);

// 设置axios基地址
axios.defaults.baseURL = 'http://localhost:8080';

app.mount('#app');