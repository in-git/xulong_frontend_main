import type { UserRouter } from '@/api/modules/user/user';
import { LOCALSTORAGE_ENUM } from '@/enum/system';
import { defineStore } from 'pinia';

type PageStore = {
  tabs: UserRouter[];
  theme: 'dark' | 'light';
};

const usePageStore = defineStore(LOCALSTORAGE_ENUM.PAGE, {
  state: (): PageStore => ({
    tabs: [],
    theme: 'light',
  }),
  persist: true,
});

export default usePageStore;
