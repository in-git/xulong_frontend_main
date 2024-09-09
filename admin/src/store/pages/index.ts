import type { UserRouter } from '@/api/modules/user/user';
import { LOCALSTORAGE_ENUM } from '@/enum/system';
import { defineStore } from 'pinia';

type PageStore = {
  tabs: UserRouter[];
  theme: 'dark' | 'light';
  showTabs: boolean;
};

const usePageStore = defineStore(LOCALSTORAGE_ENUM.PAGE, {
  state: (): PageStore => ({
    tabs: [],
    theme: 'light',
    showTabs: true,
  }),
  persist: true,
});

export default usePageStore;
