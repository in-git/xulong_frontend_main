import { ref } from "vue";

export const form = ref({
  modal: false,
  goodsId: "",
  goodsName: "",
  barCode: "",
  salesUnit: "",
  retailPrice: 0,
  memberPrice: 0,
  salePrice: 0,
  qrcodeUrl: "",
  refreshTimes: 0,
  goodsPhoto: "",
  deptId: "",
  createTime: "",
  expands: null,
});