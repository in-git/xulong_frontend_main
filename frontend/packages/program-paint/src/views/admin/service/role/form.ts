import { ref } from "vue";

export const formModal = ref({
  roleName: "",
  roleKey: "",
  roleSort: null as any,
  dataScope: "",
  menuCheckStrictly: true,
  deptCheckStrictly: true,
  status: "0",
  createBy: null,
  createTime: "",
  updateBy: null,
  updateTime: null,
  remark: "",
  params: {},
  flag: false,
  menuIds: [] as Array<string>,
  deptIds: null,
  admin: true,
  show:false,
  roleId: "",
});
