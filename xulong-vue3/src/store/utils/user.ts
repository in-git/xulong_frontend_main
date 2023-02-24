import { storeToRefs } from 'pinia';
import { userStore } from '../modules/user'

/**
 * todo: 存储用户信息
 *
 * */
export const setUserInfo = (userInfo: any) => {
    var store = storeToRefs(userStore())
    store.userInfo.value = userInfo
}

/**
 * todo: 获取用户信息
 *
 * */
export const getUserInfo = ()=>{
    var store = storeToRefs(userStore())
    return store.userInfo.value
}