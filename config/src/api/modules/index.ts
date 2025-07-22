import type { LabeledValue } from 'ant-design-vue/es/select';
import axios from 'axios';
import type { IResponse } from './types';

// export const getList = () => axios.get(`/getData`);
// export const stopShop = (id: string) => axios.get(`/stop/${id}`);

// export const verify = (data: UserForm) => axios.post(`/verify`, data);
// export const initialize = () => axios.get<IResponse<PageConfig>>(`/initialize`);
// export const abutment = (data: MainForm) =>
//   axios.post<IResponse<AbutmentResponse>>(`/abutment`, data);

export const fetchOptions = (name: string) =>
  axios.get<IResponse<LabeledValue[]>>(`/fetchOptions`, {
    params: {
      name,
    },
  });
