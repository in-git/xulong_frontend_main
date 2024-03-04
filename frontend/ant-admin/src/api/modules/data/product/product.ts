import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Product } from './types';

export const listGoods = (query?: IQuery) => {
  return axios.get<ITableResponse<Product>>('/goods/goods/list', {
    params: query,
  });
};
