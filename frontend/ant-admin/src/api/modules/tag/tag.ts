import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Tag } from './types';

// 查询价签管理列表
export const listPriceTag = (query?: IQuery) => {
  if (query) {
    query = JSON.parse(JSON.stringify(query));
    query!.mType = query!.mType.join(',');
  }
  return axios.get<ITableResponse<Tag>>('/priceTag/priceTag/list', query);
};
