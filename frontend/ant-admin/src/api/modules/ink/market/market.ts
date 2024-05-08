import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Template } from '../template/types';

// 查询模板管理列表
export function listMarket(query?: IQuery) {
  return axios.get<ITableResponse<Template>>('/template/template/market', {
    params: query,
  });
}
