import { defineStore } from 'pinia';
import type { UserState } from './types';

const useUserStore = defineStore('user', {
  state: (): UserState => ({
    loginHistory: {
      accountHistory: [],
      remember: {
        username: '',
        password: '',
        remember: true,
      },
    },
    menus: [],
    token: '',

    userInfo: {},
  }),
  persist: true,
});

export default useUserStore;
