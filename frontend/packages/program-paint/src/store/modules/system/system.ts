import { defineStore } from 'pinia';

// eslint-disable-next-line import/prefer-default-export
export const systemStore = defineStore('system', {
  state: () => {
    return {
      /* 开局提示信息 */
      showTips: true,
      tableConfig: {
        stripe: true,
        bordered: true,
        hoverable: true,
        // size: 'mini',
        tableLayoutFixed: false,
        showHeader: true,
        columnResizable: true,
        stickyHeader: true,
      },
      language: {
        message: undefined as any,
        local: 'zh',
        version: '',
      },
      theme: 'light',
    };
  },
  persist: true,
});
