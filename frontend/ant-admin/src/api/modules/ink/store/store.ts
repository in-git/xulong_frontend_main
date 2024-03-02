import type { IQuery, ITableResponse } from '@/api/config/types';
import axios from 'axios';
export interface Store {
  id: string;
  parentId: string;
  storeName: string;
  storeManager: string;
  storeNo: string;
  telephone: string;
  status: string;
  renew: string;
  expire?: any;
  details: string;
  equipmentCount?: any;
  createTime: string;
  updateTime: string;
  user: User;
}

interface User {
  userName: string;
  userId: string;
}
// 查询门店列表
export const listStore = (query?: IQuery) => {
  return axios.get<ITableResponse<Store>>('/store/store/list', {
    params: query,
  });
};
