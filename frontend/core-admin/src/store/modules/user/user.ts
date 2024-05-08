import { defineStore } from "pinia";

interface User {
  userInfo: any;
  token: string;
  paths: Array<{ [key: string]: any }>;
}
export const userStore = defineStore("user", {
  state: (): User => {
    return {
      userInfo: undefined,
      /* 用户的token */
      token: "",
      paths: []
    };
  },
  persist: true
});
export default {
  userStore
};
