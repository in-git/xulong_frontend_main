import { getGoods, listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref } from "vue";
import { goodsForm, productDraw } from "../form/data";

interface GoodsData {
  data: Goods[];
  selectedKeys: string[];
}

export const loading = ref(false);
export const goodsData = ref<GoodsData>({
  data: [],
  selectedKeys: []
});

export const goodsQuery = ref<IQueryParams>({
  total: 0,
  pageNum: 1,
  pageSize: 10,
  keyword: ""
});
export const loadGoods = async () => {
  loading.value = true;
  const data = await listGoods(goodsQuery.value);
  goodsData.value.data = data.rows;
  goodsQuery.value.total = data.total;
  loading.value = false;
};
export const editProduct = async (id: string) => {
  productDraw.value = true;
  const data = await getGoods(id);
  goodsForm.value = data.data;
};
