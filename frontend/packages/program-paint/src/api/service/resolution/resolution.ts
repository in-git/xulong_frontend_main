import { ITableResponse } from "./../../../interface/http/IAxios";
import http from "@/api/config/http";
import { IQueryParams } from "@/interface/http/IAxios";
import { Resolution } from "./types";
export interface IResolution {
  resolutionId: string;
  width: number;
  height: number;
  description: any;
  dpi: number;
  scale: number;
  code: string;
  toRotate: number;
  mode:string;
  color:string
}
export function listResolution(
  query?: IQueryParams
): Promise<ITableResponse<IResolution>> {
  return http.request({
    url: "/resolution/resolution/list",
    method: "get",
    params: query,
  });
}
// 删除resolution
export function delResolution(resolutionId: Array<string>) {
  return http.request({
    url: "/resolution/resolution/" + resolutionId,
    method: "delete",
  });
}
// 新增resolution
export function addResolution(data: Resolution) {
  return http.request({
    url: "/resolution/resolution",
    method: "post",
    data: data,
  });
}
// 修改resolution
export function updateResolution(data:Resolution) {
  return http.request({
    url: "/resolution/resolution",
    method: "put",
    data: data,
  });
}
