import http from "../config/http";
// 登录方法
export function login(username:string, password:string) {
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

