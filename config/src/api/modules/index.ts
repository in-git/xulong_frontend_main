import type { UserForm } from '@/views/main/user/data';
import axios from 'axios';

export const getList = () => axios.get(`/getData`);
export const stopShop = (id: string) => axios.get(`/stop/${id}`);

export const verify = (data: UserForm) => axios.post(`/verify`, data);
