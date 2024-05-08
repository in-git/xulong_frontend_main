import type { UserRouters } from '@/api/modules/auth/menu/types';
import { defineStore } from 'pinia';

interface LocaleLang {
  menus: UserRouters[];
  currentMenu: string[];
}
const useAuthStore = defineStore('auth', {
  state: (): LocaleLang => ({
    menus: [],
    currentMenu: [],
  }),
  persist: true,
});

export { useAuthStore };
