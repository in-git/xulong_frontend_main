// 查询模板管理列表

import http from "@/api/config/http";
import { IQueryParams, ITableResponse } from "@/interface/http/IAxios";
import { LcdTheme } from "./types";

// eslint-disable-next-line import/prefer-default-export
export function listTheme(query?: IQueryParams): Promise<ITableResponse<LcdTheme>> {
  return http.request({
    url: "/theme/template/list",
    method: "get",
    params: query
  });
}
