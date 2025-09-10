import { userStore } from "@/store/modules/user/user";

export const isYJT = () => {
  const user = userStore();
  if (user.user.admin) {
    return false;
  }
  return true;
};
