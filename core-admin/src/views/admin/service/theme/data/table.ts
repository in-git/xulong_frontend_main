import { LcdGroup } from "@/api/service/theme/types";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { useQuery, useTable } from "@/hook/useTableConfig";

export const table = useTable<LcdGroup>();

let queryObj = {
  themeName: "",
  orderByColumn: "create_time",
  queryType: "0",
  scope: ENUM_DATA_SCOPE.COMMON,
  category: ""
};
// 查询参数
export const query = useQuery({
  ...queryObj
});
// 已选中的元素数组
export const keys = ref<string[]>([]);

export const resetQuery = () => {
  query.value = useQuery({
    ...queryObj
  }).value;
};
