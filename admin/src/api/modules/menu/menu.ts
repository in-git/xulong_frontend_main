import type { IQuery, IResponse } from '@/api/config/types';
import axios from 'axios';
import type { IMenu } from './types';

const prefix = '/system/menu';

// 查询菜单列表
export const listMenu = () => {
  return axios.get<IResponse<IMenu[]>>(`${prefix}/list`);
};

export const addMenu = (data: IMenu) => {
  return axios.post(`${prefix}`, data);
};

export const updateMenu = (data: IMenu) => {
  return axios.put(`${prefix}`, data);
};

export const deleteMenu = (id: number) => {
  return axios.delete(`${prefix}/${id}`);
};

export const getMenuById = (id: number) => {
  return axios.get(`${prefix}/${id}`);
};
