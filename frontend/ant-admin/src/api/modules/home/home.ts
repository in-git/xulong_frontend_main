import type { Feedback } from '@/api/config/types';
import axios from 'axios';
import type { HomeState } from './types';

export const homeState = (type = 1) => {
  return axios.get<Feedback<HomeState>>(`/v2/sys/api/state/${type}`);
};
