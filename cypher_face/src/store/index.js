import {createStore} from "vuex";

//创建一个新的store 实例
const store = createStore({
    state(){
        return{
            username:"",
            count:0
        }
    },
    mutations:{
        increment(state){
            state.count++
        }
    }
})

export default store