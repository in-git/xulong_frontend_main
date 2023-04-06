import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";

// 查询用户列表
export function listUser(query: IQueryParams) {
  return http.request({
    url: "/system/user/list",
    method: "get",
    params: query,
  });
}
