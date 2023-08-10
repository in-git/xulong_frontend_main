import { ref } from "vue";
import { IUser } from "@/api/service/user/types";

const formData = {
  show: false,
  userName: "",
  nickName: "",
  telephone: "",
  admin: false,
  password: "",
  roles: [] as Array<string>,
  userId: "",
  roleIds: [] as Array<string>,
};
export const formModal = ref<Partial<IUser> & { show: boolean }>(formData);

export const resetForm = () => {
  formModal.value = { ...formData, show: false };
};
