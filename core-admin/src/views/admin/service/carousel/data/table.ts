import { useQuery, useTable } from "@/hook/useTableConfig";
import { ref } from "vue";

export const table = useTable({
  rowKey: "id"
});
// 查询参数
export const query = useQuery();

// 已选中的元素数组
export const keys = ref<string[]>([]);
