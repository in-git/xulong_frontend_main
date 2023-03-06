import { IQueryParams } from '@/interface/http/IAxios'
import http from '../config/http'

// 查询商品信息列表

export function listGoods(query?: IQueryParams) {
    return http.request({
        url: '/goods/goods/list',
        method: 'get',
        params: query
    })
}

// 查询商品字段列表
export function listField(query?:IQueryParams) {
    return http.request({
        url: '/goods/field/list',
        method: 'get',
        params: query
    })
}