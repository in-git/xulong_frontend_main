import { defineStore } from "pinia";

export const useLanguageStore = defineStore("language", {
  state: () => {
    return {
      local: "",
      version: ""
    };
  },
  persist: true
});
