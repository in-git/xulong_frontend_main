import { Library } from "@/api/service/library/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const reviewData = ref<TableConfig<Library>>({
  data: [],
  loading: true,
  rowKey: "resId"
});

export const reviewQuery = ref<IQueryParams>({
  total: 0,
  pageNum: 1,
  pageSize: 20,
  name: "",
  sizeId: "",
  scope: "3",
  status: "1",
  orderByColumn: "res_id",
  isAsc: "desc"
});
export const reviewKeys = ref<string[]>([]);
