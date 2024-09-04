import { defineStore } from 'pinia';
import type { UserState } from './types';

const useUserStore = defineStore('user', {
  state: (): UserState => ({
    name: '',
    token: '',
    userInfo: undefined,
    lang: 'en',
  }),
  persist: true,
});

export default useUserStore;
