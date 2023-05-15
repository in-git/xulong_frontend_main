import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";
import { IStore } from "./types";

// 查询门店列表
export function listStore(query: IQueryParams) {
  return http.request({
    url: "/store/store/list",
    method: "get",
    params: query,
  });
}
// 删除门店
export function delStore(id: Array<string>) {
  return http.request({
    url: "/store/store/" + id,
    method: "delete",
  });
}
// 新增门店
export function addStore(data: IStore) {
  return http.request({
    url: "/store/store",
    method: "post",
    data: data,
  });
}
// 修改门店
export function updateStore(data:IStore) {
  return http.request({
    url: "/store/store",
    method: "put",
    data: data,
  });
}
