import axios from "axios";
import store from "@/store/index.js";

export async function runDatabaseUpdate() {
    try {
        await axios.post('http://localhost:8080/api/spider',null,{timeout: 50 * 60000})

        store.dispatch('updateLastUpdateTime')

        return true
    }catch (error){
        console.error('❌ 数据库更新失败：', error)
        return false
    }
}