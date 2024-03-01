import type { Feedback } from '@/api/config/types';
import type { Account } from '@/store/user/types';
import axios from 'axios';
import type { Login, UserInfo, UserProfile } from './types';

export const login = (account: Account) => {
  return axios.post<Feedback<Login>>(`/login`, account);
};

export const userProfile = () => {
  return axios.get<Feedback<UserInfo>>('/system/user/profile');
};
// 修改用户个人信息
export const updateProfile = (data: Partial<UserProfile>) => {
  return axios.put<Feedback<UserProfile>>('/system/user/profile', data);
};
// 用户密码重置
export const updatePassword = (oldPassword: string, newPassword: string) => {
  return axios.put<Feedback>('/system/user/profile/updatePwd', {
    oldPassword,
    newPassword,
  });
};
