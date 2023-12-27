import { IQueryParams, ITableResponse } from '@/interface/http/IAxios';

// eslint-disable-next-line import/no-cycle
import http from '../../config/http';
import { Tag } from '../priceTag/types';
import { IResolution } from '../resolution/resolution';

// 查询商品信息列表

export function listResolution(
  query?: IQueryParams
): Promise<ITableResponse<IResolution>> {
  return http.request({
    url: '/resolution/resolution/list',
    method: 'get',
    params: query,
  });
}

export function queryResolution(): Promise<ITableResponse<IResolution>> {
  return http.request({
    url: '/resolution/resolution/query',
    method: 'get',
  });
}

// 保存下发
export function saveAndSend(data: Partial<Tag> & { goodsList: any[] }) {
  return http.request({
    url: '/priceTag/priceTag/saveAndSend',
    method: 'put',
    data,
  });
}

// 预览图片
export function preview(params: {
  goodsList: any[];
  templateId?: string;
  tagCode: string;
}) {
  return http.request({
    url: '/priceTag/priceTag/preview',
    method: 'post',
    data: params,
  });
}
