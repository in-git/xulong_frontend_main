import type { Feedback, IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Template } from './types';

export const listTemplate = (query?: IQuery) => {
  return axios.get<ITableResponse<Template>>('/template/template/list', { params: query });
};
// 删除模板管理
export const delTemplate = (id: Array<string>) => {
  return axios.delete<Feedback>(`/template/template/${id}`);
};
