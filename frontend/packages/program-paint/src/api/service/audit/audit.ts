import { IResponse } from "./../../../interface/http/IAxios";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import http from "../../config/http";
import { IAudit } from "./types";

// 查询商品信息列表

export function saasMapList(
  query?: IQueryParams
): Promise<ITableResponse<IAudit>> {
  return http.request({
    url: "saas/map/list",
    method: "get",
    params: query,
  });
}
export function auditActive(query?: {
  uid: string;
  extendParams: string;
}): Promise<IResponse<any>> {
  return http.request({
    url: "saas/map/active",
    method: "post",
    data: query,
  });
}
