import { TableConfig } from "@/interface/http/IAxios";

export const queryObject = {
  pageNum: 1,
  pageSize: 20,
  total: 0,
  orderByColumn: "goods_id",
  isAsc: "desc",
  /* Query bar code conditions */
  barCode: "",
  /* Search the condition of the product name */
  keyword: "",
  // If you need to go through another query, just create a new field here
  // These fields must come from the "./columns" file
  retailPrice: "",
  category: "",
  scope: "3"
};
export const query = ref({
  ...queryObject
});
export const selectedKeys = ref<string[]>([]);
export const table = ref<TableConfig<any>>({
  data: [],
  rowKey: "",
  loading: false
});
export const createConfig = {
  downloadLink: `/goods/goods/xlsx`,
  uploadLink: `/goods/goods/xlsx`,
  uploadText: "商品批量添加",
  uploadType: "0",
  downloadType: "0"
};
export const updateConfig = {
  downloadLink: `/goods/goods/xlsx`,
  uploadLink: `/goods/goods/xlsx`,
  uploadText: "商品批量改价",
  uploadType: "1",
  downloadType: "1"
};
export const categoryList = ref([]);
