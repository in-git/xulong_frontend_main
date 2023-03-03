import http from "../config/http";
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

export function getUserProfile() {
    return http.request({
        url: '/system/user/profile',
        method: 'get'
    })
}


// 修改用户个人信息
export function updateUserProfile(data:any) {
    return http.request({
        url: '/system/user/profile',
        method: 'put',
        data: data
    })
}