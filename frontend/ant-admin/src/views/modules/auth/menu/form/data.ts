import type { SystemMenu } from '@/api/modules/auth/menu/types';
import { openWin } from '@/data/config/window';
import MenuFormVue from './MenuForm.vue';

const menuObj: SystemMenu = {
  menuId: '',
  menuName: '',
  parentId: '',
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

export const showMenuForm = () => {
  openWin({
    component: markRaw(MenuFormVue),
    title: 'Edit System Menu',
    id: 'menu',
  });
};
export const resetForm = () => {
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
    label: 'Button',
    value: 'C',
  },
  {
    label: 'IFrame',
    value: 'F',
  },
];
