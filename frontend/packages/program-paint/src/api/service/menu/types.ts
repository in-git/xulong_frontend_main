export interface IMenu {
  menuId: string;
  menuName: string;
  parentName: string | null;
  parentId: string;
  orderNum: number;
  path: string;
  component: string;
  isFrame: 1 | 0;
  isCache: string;
  menuType: string;
  visible: string;
  status: string;
  perms: string | null;
  icon: string;
  createBy: string;
  createTime: string;
  updateBy: string;
  updateTime: string;
  remark: string;
  params: Record<string, unknown>;
  children: IMenu[];
}
