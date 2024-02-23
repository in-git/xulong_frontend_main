import type { Feedback } from '@/api/config/types';
import axios from 'axios';

export const login = (account: Account) => {
  return axios.post<Feedback<UserLogin>>(`/login`, account);
};
