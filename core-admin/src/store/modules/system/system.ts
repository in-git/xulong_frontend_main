import { defineStore } from "pinia";

// eslint-disable-next-line import/prefer-default-export
export const systemStore = defineStore("system", {
  state: () => {
    return {
      tableConfig: {
        stripe: true,
        bordered: true,
        hoverable: true,
        tableLayoutFixed: false,
        showHeader: true,
        columnResizable: true,
        stickyHeader: true
      },
      language: {
        message: undefined as any,
        local: "",
        version: ""
      },
      baseUrl: "",
      routerList: [] as any
    };
  },
  persist: true
});
