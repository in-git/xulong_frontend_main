import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { GoodsCategory } from "./types";

export function listCategory(query?: IQueryParams): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: "/goods/category/list",
    method: "get",
    params: query
  });
}
export function queryCategory(
  query?: Partial<IQueryParams>
): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: "/goods/category/query",
    method: "get",
    params: query
  });
}

export function addCategory(data?: Partial<GoodsCategory>): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: "/goods/category",
    method: "post",
    data
  });
}

export function getCateGoryDetail(id?: string): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: `/goods/category/${id}`,
    method: "get"
  });
}

export function updateCategory(
  data?: Partial<GoodsCategory>
): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: "/goods/category",
    method: "put",
    data
  });
}

export function deleteCategory(ids: string[]): Promise<ITableResponse<GoodsCategory>> {
  return http.request({
    url: `/goods/category/${ids.join(",")}`,
    method: "delete"
  });
}
