import type { Feedback, IQuery, ITableResponse } from '@/api/config/types';
import type { Account } from '@/store/user/types';
import axios from 'axios';
import type { Login, UserInfo, UserProfile } from './types';

export const login = (account: Account) => {
  return axios.post<Feedback<Login>>(`/login`, account);
};

export const userProfile = () => {
  return axios.get<Feedback<UserInfo>>('/system/user/profile');
};
export const updateProfile = (data: Partial<UserProfile>) => {
  return axios.put<Feedback<UserProfile>>('/system/user/profile', data);
};
// Reset user's password
export const updatePassword = (oldPassword: string, newPassword: string) => {
  return axios.put<Feedback>('/system/user/profile/updatePwd', {
    oldPassword,
    newPassword,
  });
};

/*  */
export const listUser = (query: IQuery) => {
  return axios.get<ITableResponse<UserProfile>>('/system/user/list', {
    params: query,
  });
};
