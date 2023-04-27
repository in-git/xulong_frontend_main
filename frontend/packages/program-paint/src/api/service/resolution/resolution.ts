import { ITableResponse } from './../../../interface/http/IAxios';
import http from '@/api/config/http';
import { IQueryParams } from '@/interface/http/IAxios';
export interface IResolution {
  resolutionId: string;
  width: number;
  height: number;
  description: string;
  dpi: number;
  scale: number;
  toRotate: number;
}
export function listResolution(query?: IQueryParams): Promise<ITableResponse<IResolution>> {
  return http.request({
    url: '/resolution/resolution/list',
    method: 'get',
    params: query
  })
}
