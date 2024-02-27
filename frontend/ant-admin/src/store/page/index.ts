import { defineStore } from 'pinia';
interface PageSettings {
  theme: string;
  locale: string;
  direction: 'ltr' | 'rtl';
  wave: boolean;
  virtual: boolean;
  size?: 'small' | 'middle' | 'large' | undefined;
  autoInsertSpaceInButton: boolean;
  menuBackground: 'light' | 'dark';
  timeout: number;
  table: {
    bordered: boolean;
  };
}
const usePageStore = defineStore('page', {
  state: (): PageSettings => ({
    theme: '',
    locale: '',
    size: 'small',
    direction: 'ltr',
    wave: true,
    virtual: true,
    autoInsertSpaceInButton: true,
    menuBackground: 'dark',
    timeout: 10000,
    table: {
      bordered: false,
    },
  }),
  persist: true,
});

export default usePageStore;
