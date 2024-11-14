import { ThemeCategory } from "@/api/service/theme/types";

export const queryObj = {};
export const table = useTable<ThemeCategory>({
  rowKey: "categoryId"
});
// 查询参数
export const query = useQuery({
  ...queryObj
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
