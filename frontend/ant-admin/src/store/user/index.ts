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
    token: '',

    userInfo: {
      admin: false,
      avatar: '',
      deptId: '',
      email: '',
      lang: '',
      loginDate: '',
      loginIp: '',
      nickName: '',
      sex: '',
      status: '',
      telephone: '',
      timezone: '',
      userId: '',
      userName: '',
    },
  }),
  persist: true,
});

export default useUserStore;
