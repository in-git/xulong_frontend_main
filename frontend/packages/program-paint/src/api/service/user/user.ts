import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { IUser } from "./types";
import { praseStrEmpty } from '@/utils/utils';

// 查询用户列表
export function listUser(query: IQueryParams): Promise<ITableResponse<IUser>> {
  return http.request({
    url: "/system/user/list",
    method: "get",
    params: query,
  });
}
// 新增用户
export function addUser(data: IUser) {
  return http.request({
    url: "/system/user",
    method: "post",
    data: data,
  });
}

// 删除用户
export function delUser(userId: string[]) {
  return http.request({
    url: "/system/user/" + userId,
    method: "delete",
  });
}

// 修改用户
export function updateUser(data: IUser) {
  return http.request({
    url: "/system/user",
    method: "put",
    data: data,
  });
}
// 查询用户详细
export function getUser(userId:string) {
  return http.request({
    url: '/system/user/' + praseStrEmpty(userId),
    method: 'get'
  })
}