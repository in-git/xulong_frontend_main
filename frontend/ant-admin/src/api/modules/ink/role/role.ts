import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';

export const listRole = (query?: IQuery) => {
  return axios.get<ITableResponse<any>>('/system/role/list', { params: query });
};
