import http from '@/api/config/http';
import { IQueryParams, ITableResponse } from '@/interface/http/IAxios';

// 查询角色列表
export function listRole(query?:IQueryParams):Promise<ITableResponse<any>> {
  return http.request({
    url: "/system/role/list",
    method: "get",
    params: query,
  });
}
