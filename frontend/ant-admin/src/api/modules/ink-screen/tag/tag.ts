import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Tag } from './types';

// 查询价签管理列表
export const listPriceTag = (query?: IQuery) => {
  return axios.get<ITableResponse<Tag>>('/priceTag/priceTag/list', {
    // @ts-ignore
    params: { ...query, mType: query.mType.join(',') },
  });
};
