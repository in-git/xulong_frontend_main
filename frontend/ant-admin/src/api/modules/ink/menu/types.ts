export interface UserRouters {
  id: string;
  path: string;
  hidden: boolean;
  component: string;
  children: UserRouters[];
  name?: string;
  meta?: Meta;
  title?: string;
}

interface Meta {
  title: string;
  icon: string;
  noCache: boolean;
}
export interface SystemMenu {
  menuId: string;
  menuName: string;
  parentId: string;
  orderNum: number;
  path: string;
  component?: string;
  isFrame: number;
  isCache: number;
  menuType: 'F' | 'C' | 'M';
  visible: '0' | '1';
  status: string;
  perms?: string;
  icon: string;
  createBy: string;
  createTime: string;
  updateBy?: string;
  updateTime?: string;
  remark?: any;
  children: any[];
}
