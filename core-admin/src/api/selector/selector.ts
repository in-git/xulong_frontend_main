import { SelectOption } from "@arco-design/web-vue";
import { fetchStoreOptions } from "../service/store/store";
import { themeCategoryTree } from "../service/theme/theme";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";

export const storeList = ref<any[]>([]);
export const themeCategoryList = ref<any[]>([]);

export const fetchStoreData = async () => {
  if (storeList.value.length === 0) {
    const data = await fetchStoreOptions();
    storeList.value = data.data;
  }
};

export const fetchThemeCategory = async (scoped: ENUM_DATA_SCOPE) => {
  const data = await themeCategoryTree(scoped);
  themeCategoryList.value = data.data?.map((v: any) => {
    v.id = v.label;
    return v;
  });
};
