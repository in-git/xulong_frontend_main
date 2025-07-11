import type { MainForm } from '@/views/AcquisitionTool';
import type { UserForm } from '@/views/AcquisitionTool/user/data';
import axios from 'axios';
import type { AbutmentResponse, IResponse, PageConfig } from './types';

export const getList = () => axios.get(`/getData`);
export const stopShop = (id: string) => axios.get(`/stop/${id}`);

export const verify = (data: UserForm) => axios.post(`/verify`, data);
export const initialize = () => axios.get<IResponse<PageConfig>>(`/initialize`);
export const abutment = (data: MainForm) =>
  axios.post<IResponse<AbutmentResponse>>(`/abutment`, data);
