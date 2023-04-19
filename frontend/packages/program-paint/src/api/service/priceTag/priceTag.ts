import http from "@/api/config/http";
import { IQueryParams, IResponse, ITableResponse } from "@/interface/http/IAxios";
import { Tag } from './types';

// 查询价签管理列表
export function listPriceTag(query?: IQueryParams):Promise<ITableResponse<Tag>> {
  return http.request({
    url: "/priceTag/priceTag/list",
    method: "get",
    params: query,
  });
}
// 删除价签管理
export function delPriceTag(tagId:Array<string>):Promise<IResponse> {
  return http.request({
    url: "/priceTag/priceTag/" + tagId,
    method: "delete",
  });
}
// 修改价签管理
export function updatePriceTag(data:Partial<Tag>) {
  return http.request({
    url: "/priceTag/priceTag",
    method: "put",
    data,
  });
}
