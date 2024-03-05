import type { SystemMenu } from '@/api/modules/auth/menu/types';
import { openWin } from '@/data/config/window';
import MenuFormVue from './MenuForm.vue';

const menuObj: SystemMenu = {
  menuId: '',
  menuName: '',
  parentId: '0',
  orderNum: 0,
  path: '',
  isFrame: 0,
  isCache: 0,
  menuType: 'M',
  visible: '0',
  status: '',
  icon: '',
  createBy: '',
  createTime: '',
  children: [],
};
export const menuForm = ref<SystemMenu>({
  ...menuObj,
});

export const openMenuForm = () => {
  openWin({
    component: markRaw(MenuFormVue),
    title: 'Edit System Menu',
    id: 'menu',
  });
};
export const resetMenuForm = () => {
  menuForm.value = {
    ...menuObj,
  };
};
export const menuTypeOptions = [
  {
    label: 'Menu',
    value: 'M',
  },
  {
    label: 'Catalogue',
    value: 'C',
  },
  {
    label: 'Button',
    value: 'F',
  },
];
export const parentOptions = [
  {
    label: 'Home',
    value: '0',
  },
  {
    label: 'Other',
    value: '1',
  },
];
