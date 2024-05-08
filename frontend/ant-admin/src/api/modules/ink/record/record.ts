import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';

export const listRecord = (query?: IQuery) => {
  return axios.get<ITableResponse<any>>('/sendqueue/sendqueue/list', {
    params: query,
  });
};
