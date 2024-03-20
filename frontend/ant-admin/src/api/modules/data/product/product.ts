import type { Feedback, IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Field } from '../field/types';
import type { Product } from './types';

export const listGoods = (query?: IQuery) => {
  return axios.get<ITableResponse<Product>>('/goods/goods/list', {
    params: query,
  });
};
// 查询商品扩展字段
export const findGoodsExpandFields = (loadAll = true) => {
  return axios.get<Feedback<Field[]>>(`/goods/goods/findGoodsExpandFields`, {
    params: {
      loadAll,
    },
  });
};
export const getGoods = (goodsId: string) => {
  return axios.get<Feedback<Product>>(`/goods/goods/${goodsId}`);
};

export const updateProduct = (data: Product) => {
  return axios.put<Feedback>(`/goods/goods`, data);
};
