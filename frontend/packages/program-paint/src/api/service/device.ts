import { ITableResponse } from './../../interface/http/IAxios';
import { IQueryParams } from '@/interface/http/IAxios'
import http from '../config/http'

// 查询商品信息列表

export function listResolution(query?: IQueryParams):Promise<ITableResponse<any>> {
    return http.request({
        url: '/resolution/resolution/list',
        method: 'get',
        params: query
    })
}