import { SelectOption } from "@arco-design/web-vue";
import { fetchStoreOptions } from "../service/store/store";
import { themeCategoryTree } from "../service/theme/theme";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { queryModel } from "../service/model/model";
import { Goods } from "../service/goods/types";
import { IQuery } from "@/interface/http/IAxios";
import { listGoods } from "../service/goods/goods";

const productList = ref<Goods[]>([]);
const storeList = ref<any[]>([]);
const themeCategoryList = ref<SelectOption[]>([]);
const deviceSizeOption = ref<SelectOption[]>([]);
const fetchStoreData = async (forceUpdate = false) => {
  if (forceUpdate) {
    storeList.value = [];
  }

  if (storeList.value.length === 0) {
    const data = await fetchStoreOptions();
    storeList.value = data.data;
  }
};

const fetchThemeCategory = async (scoped: ENUM_DATA_SCOPE) => {
  const data = await themeCategoryTree(scoped);
  themeCategoryList.value = data.data?.map((v: any) => {
    v.id = v.label;
    return v;
  });
};
/* 获取LCD尺寸列表 */
const fetchDeviceSizeOption = async () => {
  const data = await queryModel();
  deviceSizeOption.value = data.data.map((item: any) => {
    return {
      label: item.description,
      value: item.id
    };
  });
};

const fetchProducts = async (query: IQuery, refresh = false) => {
  if (refresh) {
    productList.value = [];
  }
  if (productList.value.length === 0) {
    const data = await listGoods(query);
    productList.value = data.rows;
  }
};
export {
  productList,
  deviceSizeOption,
  storeList,
  themeCategoryList,
  fetchStoreData,
  fetchThemeCategory,
  fetchProducts,
  fetchDeviceSizeOption
};
