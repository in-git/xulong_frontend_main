import { Goods } from "@/api/service/goods/types";
import { ref } from "vue";

// eslint-disable-next-line import/prefer-default-export
export const productDraw = ref(false);
export const goodsForm = ref<Goods>({
  goodsId: "",
  goodsName: "",
  barCode: undefined,
  salesUnit: "",
  retailPrice: undefined,
  memberPrice: undefined,
  salePrice: undefined,
  qrcodeUrl: "",
  refreshTimes: "",
  goodsPhoto: "",
  deptId: "",
  createTime: "",
  expands: [],
  department: "",
  category: "",
  model: "",
  tagCount: [],
  shelfLife: "",
  specif: "",
  sku: "",
  stock: undefined,
  itemNo: "",
  promotionBegin: "",
  promotionEnd: "",
  productionDate: "",
  warehouse: "",
  freightSpace: "",
  share: "0",
  grade: "",
  mode: "",
  origin: "",
  disable: false,
  goodsVideo: ""
});
