import type { UserRouter } from '@/api/modules/user/user';
import { defineStore } from 'pinia';

type PageStore = {
  tabs: UserRouter[];
  theme: 'dark' | 'light';
};

const usePageStore = defineStore('page', {
  state: (): PageStore => ({
    tabs: [],
    theme: 'light',
  }),
  persist: true,
});

export default usePageStore;
