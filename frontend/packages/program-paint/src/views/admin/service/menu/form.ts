import { IMenu } from "@/api/service/menu/types";
import { ref } from "vue";

export const showForm = ref(false);

const formObject: IMenu = {
  menuId: "",
  menuName: "",
  parentName: null,
  parentId: "0",
  orderNum: undefined as any,
  path: "",
  component: "",
  isFrame: "1",
  isCache: "1",
  menuType: "目录",
  visible: "0",
  status: "0",
  perms: null,
  icon: "#",
  createBy: "",
  createTime: "",
  updateBy: "",
  updateTime: "",
  remark: "",
  params: {},
  children: [],
  meta: undefined
};
// eslint-disable-next-line import/prefer-default-export
export const formData = ref({
  ...formObject
});
export const resetForm = () => {
  formData.value = {
    ...formObject
  };
};
