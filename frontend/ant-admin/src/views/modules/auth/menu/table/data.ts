import type { IQuery } from '@/api/config/types';
import { listMenu } from '@/api/modules/auth/menu/menu';
import type { SystemMenu } from '@/api/modules/auth/menu/types';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import { buildTree } from '@/utils/data/tree';
import { useCloned } from '@vueuse/core';
import { menuForm, showMenuForm } from '../form/data';

export const menuData = ref<SystemMenu[]>([]);
export const menuRawData = ref<SystemMenu[]>([]);

type MenuQuery = {
  menuName: string;
};
export const menuQuery = ref<IQuery<MenuQuery>>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  pageSize: 30,
  menuName: '',
});
export const loadMenuData = async () => {
  tableLoading.value = true;
  const { data } = await listMenu(menuQuery.value);
  menuRawData.value = data.data;
  menuData.value = buildTree(useCloned(data.data).cloned.value);
  menuQuery.value.total = menuData.value.length;
  tableLoading.value = false;
};
export const editMenu = (item: SystemMenu) => {
  menuForm.value = item;
  showMenuForm();
};

export const deleteMenu = () => {};

export const menuColumns: DefaultColumn = [
  {
    title: '菜单名称',
    dataIndex: 'menuName',
    default: true,
  },
  {
    title: '排序',
    dataIndex: 'orderNum',
    default: true,
  },
  {
    title: '路径',
    dataIndex: 'path',
    default: true,
  },
  {
    title: '图标',
    dataIndex: 'icon',
    default: true,
  },
  {
    title: 'ID',
    dataIndex: 'menuId',
    default: true,
  },

  {
    title: '组件路径',
    dataIndex: 'component',
    default: true,
  },
  {
    title: '菜单类型',
    dataIndex: 'menuType',
    default: true,
  },
  {
    title: '操作',
    dataIndex: 'optional',
    default: true,
    fixed: 'right',
  },
];
