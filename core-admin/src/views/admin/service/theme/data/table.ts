import { LcdThemeResponse } from "@/api/service/theme/types";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { useQuery, useTable } from "@/hook/useTableConfig";
import { ref } from "vue";

export const table = useTable<LcdThemeResponse>();

type Query = {
  themeName: string;
  queryType: "0" | "1";
};
// 查询参数
export const query = useQuery<Query>({
  themeName: "",
  orderByColumn: "create_time",
  queryType: "0",
  scope: ENUM_DATA_SCOPE.THIS_SHOP
});
useQuery();
// 已选中的元素数组
export const keys = ref<string[]>([]);
