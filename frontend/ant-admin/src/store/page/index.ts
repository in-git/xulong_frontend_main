import { defineStore } from 'pinia';
import type { PageSettings } from './types';

const usePageStore = defineStore('page', {
  state: (): PageSettings => ({
    theme: '#00a6fb',
    locale: '',
    size: 'small',
    direction: 'ltr',
    wave: true,
    virtual: true,
    autoInsertSpaceInButton: true,
    menuBackground: 'dark',
    timeout: 10000,
    // baseUrl: 'http://192.168.0.128:9020/epts-api',
    baseUrl: 'http://47.104.145.175:9020/epts-api',
    table: {
      bordered: false,
      size: 'middle',
      sticky: true,
    },
    pagination: {
      pageSize: 10,
      showQuickJumper: true,
      showLessItems: true,
      simple: true,
      height: 660,
    },
  }),
  persist: true,
});

export default usePageStore;
