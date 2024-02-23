import type { Feedback } from '@/api/config/types';
import axios from 'axios';
import type { UserRouters } from './types';

export const getRouters = () => {
  return axios.get<Feedback<UserRouters[]>>(`/getRouters`);
};
