import { useCloned } from '@vueuse/core';
import { ref } from 'vue';

export interface Tree {
  title: string;
  key: string;
  selected: boolean;
  children: Tree[];
}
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
  menuIds: new Set(),
  deptIds: null,
  admin: true,
  roleId: '',
};
export const formModal = ref({
  ...obj,
});

export const treeData = ref<Tree[]>([]);
/* 重置表格 */
export const resetForm = () => {
  formModal.value = {
    ...obj,
  };
  console.log(formModal.value.menuIds);
  treeData.value.forEach((e) => {
    e.selected = false;
    e.children.forEach((v) => {
      v.selected = false;
    });
  });
};
