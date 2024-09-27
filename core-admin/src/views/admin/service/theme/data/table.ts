import { LcdThemeResponse } from "@/api/service/theme/theme";
import { LcdTheme } from "@/api/service/theme/types";
import { useQuery, useTable } from "@/hook/useTableConfig";
import { IQueryParams } from "@/interface/http/IAxios";
import { ref } from "vue";

export const table = useTable<LcdThemeResponse>();

// 查询参数
export const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  isAsc: "desc",
  themeName: "",
  orderByColumn: "create_time",
  scope: "3",
  queryType: "0"
});
useQuery();
// 已选中的元素数组
export const keys = ref<string[]>([]);
