import { defineStore } from 'pinia';
interface LocaleLang {
  locale: string;
  langPackage: any;
}
const useLangStore = defineStore('lang', {
  state: (): LocaleLang => ({
    locale: 'zh_CN',
    langPackage: {},
  }),
  persist: true,
});

export { useLangStore };
