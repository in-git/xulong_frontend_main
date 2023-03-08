import { IResponse } from './../../interface/http/IAxios';
import http from "../config/http";
import { updateFile } from './utils';
// 登录方法
export function login(username: string, password: string) {
    const data = {
        username,
        password,
        // code,
        // uuid
    }
    return http.request({
        url: "/login",
        method: "post",
        data
    })
}

/* 获取用户信息 */
export function getUserProfile() {
    return http.request({
        url: '/system/user/profile',
        method: 'get'
    })
}


// 修改用户个人信息
export function updateUserProfile(data: any) {
    return http.request({
        url: '/system/user/profile',
        method: 'put',
        data: data
    })
}


// 用户头像上传
export function uploadAvatar(data: File): Promise<IResponse> {
    return new Promise((response) => {
        updateFile(data, '/system/user/profile/avatar',).then(res => {
            response(res.data)
        })
    })
}



// 获取路由
export const getRouters = () => {
    return http.request({
        url: '/getRouters',
        method: 'get'
    })
}