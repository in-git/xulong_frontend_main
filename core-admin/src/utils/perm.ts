import { userStore } from "@/store/modules/user/user";

export const isSelf = (deptId: string) => {
  const store = userStore();
  return store.$state.user.deptId !== deptId;
};
