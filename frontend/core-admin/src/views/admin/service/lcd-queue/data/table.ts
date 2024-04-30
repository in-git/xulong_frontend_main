import { LibrarySize } from "@/api/service/library/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const table = ref<TableConfig<LibrarySize>>({
  rowKey: "",
  data: [],
  loading: false
});

// 查询参数
export const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  orderByColumn: "send_time",
  isAsc: "desc"
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
