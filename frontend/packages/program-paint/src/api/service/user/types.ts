export interface IUser {
  platform: string;
  userId?: string;
  userName: string;
  nickName: string;
  email?: string;
  telephone: string;
  sex?: string;
  avatar?: string;
  status?: string;
  loginIp?: string;
  loginDate?: string;
  createBy?: string;
  createTime?: string;
  updateBy?: string;
  updateTime?: string;
  params?: any;
  roles: any[];
  roleIds: Array<string>;
  admin?: boolean;
  password?: string;
  deptId: string;
  storeNo: string;
}
