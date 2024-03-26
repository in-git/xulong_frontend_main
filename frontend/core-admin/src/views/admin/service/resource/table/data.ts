import { listGoods } from "@/api/service/goods/goods";
import { Goods } from "@/api/service/goods/types";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref } from "vue";

interface GoodsData {
  data: Goods[];
}

export const loading = ref(false);
export const goodsData = ref<GoodsData>({
  data: []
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
