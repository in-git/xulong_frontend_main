import type { Feedback, IDataResponse, IQuery } from '@/api/config/types';
import axios from 'axios';
import type { SystemMenu, UserRouters } from './types';

export const getRouters = () => {
  return axios.get<Feedback<UserRouters[]>>(`/getRouters`);
};

export const listMenu = (query?: IQuery) => {
  return axios.get<IDataResponse<SystemMenu>>('/system/menu/list', { params: query });
};

// 修改菜单
export const updateMenu = (data: SystemMenu) => {
  return axios.put<Feedback>('/system/menu', data);
};

export const addMenu = (data: SystemMenu) => {
  return axios.post<Feedback>('/system/menu', data);
};

export const delMenu = (id: string) => {
  return axios.delete<Feedback>(`/system/menu/${id}`);
};
