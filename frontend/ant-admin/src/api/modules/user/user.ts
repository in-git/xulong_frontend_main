import type { Feedback } from '@/api/config/types';
import axios from 'axios';
import type { Login, UserInfo } from './types';

export const login = (account: Account) => {
  return axios.post<Feedback<Login>>(`/login`, account);
};

export const userProfile = () => {
  return axios.get<Feedback<UserInfo>>('/system/user/profile');
};
