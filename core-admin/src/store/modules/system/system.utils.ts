import { storeToRefs } from "pinia";
import { systemStore } from "./system";

export const getTableConfig = () => {
  return storeToRefs(systemStore()).tableConfig;
};

export const getLanguage = () => {
  return storeToRefs(systemStore()).language;
};

export const setLanguage = (local: string, message: any) => {
  const store = systemStore();
  store.$state.language.local = local;
  store.$state.language.message = message;
};
