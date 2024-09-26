import { LcdTheme, LcdThemeResponse } from "@/api/service/theme/types";
import { useQuery, useTable } from "@/hook/useTableConfig";
import { IQuery } from "@/interface/http/IAxios";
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
  queryType: "0"
});
useQuery();
// 已选中的元素数组
export const keys = ref<string[]>([]);
