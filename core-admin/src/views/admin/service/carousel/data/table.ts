import { AppCarousel } from "@/api/service/carousel/carousel";
import { useQuery, useTable } from "@/hook/useTableConfig";

export const table = useTable<AppCarousel>({
  rowKey: "id"
});
// 查询参数
export const query = useQuery();

// 已选中的元素数组
export const keys = ref<string[]>([]);
