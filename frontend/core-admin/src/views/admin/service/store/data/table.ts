import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const table = ref<TableConfig<any>>({
  rowKey: "",
  data: [],
  loading: false
});

// 查询参数
export const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  isAsc: "desc",
  orderByColumn: "create_time",
  storeName: "",
  user: {
    userName: ""
  }
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
