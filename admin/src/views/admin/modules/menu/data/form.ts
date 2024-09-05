import type { IMenu } from '@/api/modules/auth/menu';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: IMenu = {
  menuId: '',
  menuName: '',
  parentName: null,
  parentId: '',
  orderNum: 0,
  path: '',
  component: '',
  isFrame: 0,
  isCache: '',
  menuType: 'M',
  visible: '',
  status: '',
  perms: '',
  icon: '',
  createBy: '',
  createTime: '',
  updateBy: '',
  updateTime: '',
  remark: '',
  params: undefined,
  children: [],
  meta: undefined,
};
export const form = ref({ ...formObj });

export const formRef = ref();

export const resetForm = () => {
  form.value = {
    ...formObj,
  };
};
export const formRules: Record<string, Rule[]> = {};
