import http from "../config/http";
export function login(data?: any) {
    return http.request({
        url: "/login",
        method: "post",
        data
    })
}