import type { UserRouter } from '@/api/modules/user/user';
import { defineStore } from 'pinia';
type PageStore = {
  tabs: UserRouter[];
};
const usePageStore = defineStore('page', {
  state: (): PageStore => ({
    tabs: [],
  }),
  persist: true,
});

export default usePageStore;
