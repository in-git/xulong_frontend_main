import http from '@/api/config/http';
import { IQueryParams } from '@/interface/http/IAxios';

// 查询门店列表
export function listStore(query:IQueryParams) {
    return http.request({
      url: '/store/store/list',
      method: 'get',
      params: query
    })
  }
// 删除门店
export function delStore(id:Array<string>) {
    return http.request({
      url: '/store/store/' + id,
      method: 'delete'
    })
  }