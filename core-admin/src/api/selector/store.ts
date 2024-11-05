import { LabelValue } from "@arco-design/web-vue/es/tree-select/interface";
import { fetchStoreOptions } from "../service/store/store";

export const storeList = ref<LabelValue[]>([]);

export const fetchStoreData = async () => {
  if (storeList.value.length === 0) {
    const data = await fetchStoreOptions();
    storeList.value = data.data;
  }
};
