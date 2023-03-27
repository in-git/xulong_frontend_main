import { IQueryParams, ITableResponse } from '@/interface/http/IAxios'
import http from '../../config/http'

// 查询模板管理列表
export function listTemplate(query?: IQueryParams):Promise<ITableResponse> {
  return http.request({
    url: "/template/template/list",
    method: "get",
    params: query,
  });
}


// 查询模板管理列表
export function previewTpl(data:any) {
  return http.request({
    url: "/template/template/previewTpl",
    method: "post",
    data,
  });
}


// 查询模板管理详细
export function getTemplate(id:string) {
  return http.request({
    url: "/template/template/" + id,
    method: "get",
  });
}
// 新增模板管理
export function saveTpl(data:any) {
  return http.request({
    url: "/template/template/saveTpl",
    method: "post",
    data: data,
  });
}