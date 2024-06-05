// 查询模板管理列表

import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { LcdTheme } from "./types";

export function listTheme(query?: IQueryParams): Promise<ITableResponse<LcdTheme>> {
  return http.request({
    url: "/theme/template/list",
    method: "get",
    params: query
  });
}

export const getTheme = (id: string) => {
  return http.request({
    url: `/theme/template/${id}`,
    method: "get"
  });
};
