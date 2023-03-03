import { IQueryParams } from '@/interface/http/IAxios'
import http from '../config/http'

// 查询商品信息列表

export function listResolution(query?: IQueryParams) {
    return http.request({
        url: '/resolution/resolution/list',
        method: 'get',
        params: query
    })
}