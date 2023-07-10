import http from "@/api/config/http";
import {
  IQueryParams,
  ITableResponse,
  IResponse,
} from "@/interface/http/IAxios";

// 查询下发队列列表
export function jobsList(query?: IQueryParams): Promise<ITableResponse<any>> {
  return http.request({
    url: "/jobs/jobs/list",
    method: "get",
    params: query,
  });
}
// 查询下发队列列表
export function delJobs(query?: IQueryParams): Promise<IResponse<any>> {
  return http.request({
    url: "/jobs/jobs/list",
    method: "get",
    params: query,
  });
}

// 查询下发队列列表
export function addJobs(data: any): Promise<IResponse<any>> {
  return http.request({
    url: "/jobs/jobs",
    method: "post",
    data,
  });
}
