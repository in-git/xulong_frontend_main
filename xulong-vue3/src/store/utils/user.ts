import { storeToRefs } from 'pinia';
import { userStore } from '../modules/user'
import { clearToken } from './system';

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
export const getUserInfo = () => {
    var store = storeToRefs(userStore())
    return store.userInfo.value
}

/**
 * todo: 清空所有用户数据
 *
 * */
export const deleteUserInfo = () => {
    var store = storeToRefs(userStore())
    clearToken()
    store.userInfo.value = null
}