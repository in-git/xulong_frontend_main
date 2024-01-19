export interface IMenu {
  menuId: string;
  menuName: string;
  parentName: string | null;
  parentId: string;
  orderNum: number;
  path: string;
  component: string;
  isFrame: string;
  isCache: string;
  menuType: "M" | "F" | "C";
  visible: string;
  status: string;
  perms: string;
  icon: string;
  createBy: string;
  createTime: string;
  updateBy: string;
  updateTime: string;
  remark: string;
  params: Record<string, unknown>;
  children: IMenu[];
  meta: any;
}
