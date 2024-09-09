import type { SystemRole } from '@/api/modules/auth/roles';
import { STATUS_ENUM } from '@/enum/system';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: SystemRole = {
  roleName: '',
  roleKey: '',
  roleSort: 0,
  dataScope: '',
  menuCheckStrictly: false,
  deptCheckStrictly: false,
  status: STATUS_ENUM.NORMAL,
  createTime: '',
  remark: '',
  params: undefined,
  flag: false,
  menuIds: [],
  admin: false,
  roleId: '',
};
export const form = ref<SystemRole>({
  ...formObj,
});

export const formRef = ref();

export const resetForm = () => {
  form.value = {
    ...formObj,
  };
};
export const formRules: Record<string, Rule[]> = {
  roleName: [{ required: true }],
};
