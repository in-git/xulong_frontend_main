import http from '@/api/config/http';
import {
  IQueryParams,
  IResponse,
  ITableResponse,
} from '@/interface/http/IAxios';
import { Font } from './types';

export function queryFont(query?: IQueryParams): Promise<ITableResponse<Font>> {
  return http.request({
    url: '/fonts/fonts/list',
    method: 'get',
    params: query,
  });
}
export function font(data?: IQueryParams): Promise<IResponse<Font>> {
  return http.request({
    url: '/fonts/fonts',
    method: 'post',
    data,
  });
}
export function deleteFont(id: string): Promise<IResponse<Font>> {
  return http.request({
    url: `/fonts/fonts/${id}`,
    method: 'delete',
  });
}
