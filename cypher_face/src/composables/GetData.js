import { ref } from 'vue';
import NewsService from '@/api/news.js';

export default {
    setup() {
        const articles = ref([]);
        const loading = ref(false);
        const error = ref(null);

        const fetchData = async () => {
            loading.value = true;
            error.value = null;
            try {
                const data = await NewsService.getAllNews();
                console.log('API返回数据:', data); // 打印全部数据
                articles.value = data.slice(0, 8); // 只保留前8条
            } catch (err) {
                console.error('完整错误:', err);
                error.value = err;
            } finally {
                loading.value = false;
            }
        };
        // 在调用API的地方添加
        NewsService.getAllNews()
            .then(data => console.log('获取数据成功:', data))
            .catch(err => console.error('完整错误详情:', err));

        fetchData();

        return { articles, loading, error, fetchData, remove, addDummy, edit };
    }
};
