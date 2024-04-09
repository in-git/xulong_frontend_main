import { defineStore } from "pinia";

interface User {
  userInfo: any;
  token: string;
}
export const userStore = defineStore("user", {
  state: (): User => {
    return {
      userInfo: undefined,
      /* 用户的token */
      token: ""
    };
  },
  persist: true
});
export default {
  userStore
};
