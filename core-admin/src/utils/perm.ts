import { userStore } from "@/store/modules/user/user";

// eslint-disable-next-line import/prefer-default-export
export const isSelf = (deptId: string) => {
  const store = userStore();
  return store.$state.user.deptId !== deptId;
};
