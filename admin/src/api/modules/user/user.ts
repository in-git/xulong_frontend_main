import { type IResponse } from '@/api/config/types';
import axios from 'axios';

type LoginForm = {
  username: string;
  password: string;
};

interface LoginResponse {
  expire: number;
  type: string;
  token: string;
}
export interface UserRouter {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  meta: Meta;
  children: UserRouter[];
}

interface Meta {
  title: string;
  icon: string;
  noCache: boolean;
  link: null;
}

// 登录方法
export const login = (data: LoginForm) => {
  return axios.post<IResponse<LoginResponse>>('/login', { ...data });
};
export const userRouters = () => {
  return axios.get<IResponse<UserRouter[]>>('/getRouters');
};
