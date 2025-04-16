import { useQuery } from "@/hook/useTableConfig";

export const table = useTable({
  rowKey: "recordId"
});

// 查询参数
export const query = useQuery({
  isAsc: "desc",
  orderByColumn: "create_time",
  pageSize: 50
});
// 已选中的元素数组
export const keys = ref<string[]>([]);
