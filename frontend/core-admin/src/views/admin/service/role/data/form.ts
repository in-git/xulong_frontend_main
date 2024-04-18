import { ref } from "vue";

interface Role {
  roleName: string;
  roleKey: string;
  roleSort: number;
  dataScope: string;
  menuCheckStrictly: boolean;
  deptCheckStrictly: boolean;
  status: string;
  createBy?: any;
  createTime: string;
  updateBy?: any;
  updateTime?: any;
  remark: string;
  params: any;
  flag: boolean;
  menuIds: any[];
  deptIds?: any;
  admin: boolean;
  roleId: string;
}

export const showForm = ref(false);
const formObj: Role = {
  roleId: "",
  roleName: "",
  roleKey: "",
  roleSort: 0,
  menuIds: [],
  dataScope: "",
  menuCheckStrictly: true,
  deptCheckStrictly: true,
  status: "0",
  createBy: "",
  createTime: "",
  admin: true,
  updateBy: "",
  updateTime: "",
  params: {},
  remark: "",
  flag: false
};
export const form = ref<any>({
  ...formObj
});

export const sizeResetForm = () => {
  form.value = {
    ...formObj
  };
};
