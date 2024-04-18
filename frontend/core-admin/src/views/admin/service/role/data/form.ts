import { ref } from "vue";

interface Role {
  roleId: string;
  roleName: string;
  roleKey: string;
  roleSort: number;
  dataScope: string;
  menuCheckStrictly: boolean;
  status: string;
  deptId: string;
  createBy: string;
  createTime: string;
  updateBy: string;
  updateTime: string;
  remark?: any;
  disable: boolean;
  i18n: boolean;
  admin: boolean;
}
export const showForm = ref(false);
const formObj: Role = {
  roleId: "",
  roleName: "",
  roleKey: "",
  roleSort: 0,
  dataScope: "",
  menuCheckStrictly: false,
  status: "",
  deptId: "",
  createBy: "",
  createTime: "",
  updateBy: "",
  updateTime: "",
  disable: false,
  i18n: false,
  admin: false
};
export const form = ref<any>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
