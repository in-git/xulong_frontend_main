import { IQueryParams } from '@/interface/IAxios'
import http from '../config/http'

// 查询商品信息列表

export function listGoods(query?: IQueryParams) {
    return http.request({
        url: '/goods/goods/list',
        method: 'get',
        params: query
    })
}