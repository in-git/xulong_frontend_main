import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { User } from './types';

// 查询用户列表
export function listUser(query: IQueryParams):Promise<ITableResponse<User>> {
  return http.request({
    url: "/system/user/list",
    method: "get",
    params: query,
  });
}
