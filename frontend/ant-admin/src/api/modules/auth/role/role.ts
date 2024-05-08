import type { IDataResponse, IQuery } from '@/api/config/types';
import axios from 'axios';
export interface Role {
  roleId: string;
  roleName: string;
  roleKey: string;
  roleSort: number;
  dataScope: string;
  menuCheckStrictly: boolean;
  status: string;
  deptId: string;
  createBy: string;
  createTime: string;
  updateBy: string;
  updateTime?: string;
  remark: string;
  disable: boolean;
  i18n: boolean;
  admin: boolean;
}
// 查询角色列表
export const listRole = (query?: IQuery) => {
  return axios.get<IDataResponse<Role>>('/system/role/list', {
    params: query,
  });
};
