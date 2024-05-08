import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
import type { Resolution } from './types';

export const listResolution = (query?: IQuery) => {
  return axios.get<ITableResponse<Resolution>>('/resolution/resolution/list', {
    params: query,
  });
};
