import http from '@/api/config/http'
import { IQueryParams } from '@/interface/http/IAxios'

// 查询商品字段列表
export function listField(query?:IQueryParams) {
  return http.request({
    url: '/goods/field/list',
    method: 'get',
    params: query
  })
}
// 删除商品字段
export function delField(fieldId:Array<string>) {
    return http.request({
      url: '/goods/field/' + fieldId,
      method: 'delete'
    })
  }