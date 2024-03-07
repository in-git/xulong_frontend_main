import type { Feedback, IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { AdditionalField, Field } from './types';

// 查询商品字段列表
export const listField = (query?: IQuery) => {
  return axios.get<ITableResponse<Field>>('/goods/field/list', {
    params: query,
  });
};
// 删除商品字段
export const delField = (fieldId: Array<string>) => {
  return axios.delete<Feedback>(`/goods/field/${fieldId}`);
};
// 新增商品字段
export const createField = (data: Field) => {
  return axios.post<Feedback>('/goods/field', data);
};
// 修改商品字段
export const updateField = (data: Field) => {
  return axios.put('/goods/field', data);
};
export const expandFields = (loadAll = true) => {
  return axios.get<Feedback<AdditionalField[]>>('/goods/goods/findGoodsExpandFields', {
    params: {
      loadAll,
    },
  });
};
