import { defineStore } from 'pinia';

// eslint-disable-next-line import/prefer-default-export
export const userStore = defineStore('user', {
  state: () => {
    return {
      userInfo: null as any,
      /* 用户的token */
      token: '',
      nickname: '',
    };
  },
  persist: true,
});
