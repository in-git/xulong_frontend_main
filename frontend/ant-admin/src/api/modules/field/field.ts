import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Field } from './types';

// 查询商品字段列表
export const listField = (query?: IQuery) => {
  return axios.get<ITableResponse<Field>>('/goods/field/list', {
    params: query,
  });
};
