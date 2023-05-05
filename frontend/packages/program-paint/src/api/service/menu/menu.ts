import http from '@/api/config/http';
import { IQueryParams } from '@/interface/http/IAxios';

// 查询菜单列表
export function listMenu(query:IQueryParams) {
  return http.request({
    url: "/system/menu/list",
    method: "get",
    params: query,
  });
}
