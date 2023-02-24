import { storeToRefs } from 'pinia'
import { systemStore } from '../modules/system'

/**
 * todo: 设置token
 *
 * */
export const setToken = (token: string) => {
    var store = storeToRefs(systemStore())
    store.token.value = token
}

/**
 * todo: 导出token
 *
 * */
export const getToken = () => {
    return storeToRefs(systemStore()).token.value
}

/**
 * todo: 清空token
 *
 * */
export const clearToken = ()=>{
    var store = storeToRefs(systemStore())
    store.token.value = ""
}