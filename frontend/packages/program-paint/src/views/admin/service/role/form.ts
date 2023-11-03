import { useCloned } from '@vueuse/core';
import { ref } from 'vue';

/* 表格对象 */
const obj = {
  roleName: '',
  roleKey: '',
  roleSort: null as any,
  dataScope: '',
  menuCheckStrictly: true,
  deptCheckStrictly: true,
  status: '0',
  createBy: null,
  createTime: '',
  updateBy: null,
  updateTime: null,
  remark: '',
  params: {},
  flag: false,
  menuIds: [] as Array<string>,
  deptIds: null,
  admin: true,
  show: false,
  roleId: '',
};
export const formModal = ref(obj);

/* 重置表格 */
export const resetForm = () => {
  formModal.value = useCloned(obj).cloned.value;
};
