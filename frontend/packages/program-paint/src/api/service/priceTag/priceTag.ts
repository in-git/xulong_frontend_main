import http from "@/api/config/http";
import { IQueryParams, IResponse } from "@/interface/http/IAxios";

// 查询价签管理列表
export function listPriceTag(query: IQueryParams) {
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
