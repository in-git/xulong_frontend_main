import { IUser } from "@/api/service/user/types";
import { ref } from "vue";

interface UserData {
  roleIds: string[];
  roles: any[];
  user: IUser | undefined;
}
export const userData = ref<UserData>({
  roleIds: [],
  roles: [],
  user: undefined
});
export const showForm = ref(false);
const formObj: UserData = {
  roleIds: [],
  roles: [],
  user: undefined
};

export const sizeResetForm = () => {
  userData.value = {
    ...formObj
  };
};
export const userObj = {
  userName: "",
  nickName: "",
  telephone: "",
  roles: [],
  roleIds: [],
  deptId: "",
  storeNo: "",
  platform: ""
};
export const userForm = ref<IUser>({
  ...userObj
});
export const resetForm = () => {
  userForm.value = {
    ...userObj
  };
};
