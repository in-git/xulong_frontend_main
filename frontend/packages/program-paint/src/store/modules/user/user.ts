import { nanoid } from "nanoid";
import { defineStore } from "pinia";
import { IUser } from "@/api/service/user/types";

export const userStore = defineStore("user", {
  state: () => {
    return {
      userInfo: null as any,
      /* 用户的token */
      token: "",
      nickname: "",
    };
  },
  persist: true,
});
