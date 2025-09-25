import { useQuery } from "@/hook/useTableConfig";
import { TableConfig } from "@/interface/IAxios";

export const table = ref<TableConfig<any>>({
  rowKey: "id",
  data: [],
  loading: false,
  keys: []
});

// 查询参数
export const query = useQuery({
  isAsc: "desc",
  orderByColumn: "create_time",
  storeName: "",
  keyword: ""
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
