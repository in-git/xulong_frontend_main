import { storeToRefs } from "pinia";
import { systemStore } from "./system";

export const getTableConfig = () => {
  return storeToRefs(systemStore()).tableConfig;
};

export const getLanguage = () => {
  return storeToRefs(systemStore()).language;
};

export const setLanguage = (local: string) => {
  const store = systemStore();
  store.$state.language.local = local;
};
