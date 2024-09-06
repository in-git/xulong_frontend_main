import type { IStore } from '@/api/modules/auth/store';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: IStore = {
  id: '',
  parentId: '',
  storeName: '',
  storeManager: '',
  telephone: '',
  equipmentCount: null,
  createTime: '',
  username: '',
  password: '',
  userId: '',
  storeNo: '',
};

export const form = ref();

export const formRef = ref();

export const resetForm = () => {
  form.value = {
    ...formObj,
  };
};
export const formRules: Record<string, Rule[]> = {};
