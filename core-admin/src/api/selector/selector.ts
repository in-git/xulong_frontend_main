import { LabelValue } from "@arco-design/web-vue/es/tree-select/interface";
import { fetchStoreOptions } from "../service/store/store";
import { themeCategory } from "../service/theme/theme";

export const storeList = ref<LabelValue[]>([]);
export const themeCategoryList = ref<any[]>([]);

export const fetchStoreData = async () => {
  if (storeList.value.length === 0) {
    const data = await fetchStoreOptions();
    storeList.value = data.data;
  }
};

export const fetchThemeCategory = async () => {
  const data = await themeCategory();
  console.log(data.data);

  themeCategoryList.value = data.data;
};
