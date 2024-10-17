import { LibrarySize } from "@/api/service/library/types";
import { useQuery, useTable } from "@/hook/useTableConfig";
import { ref } from "vue";

export const table = useTable<LibrarySize>();

// 查询参数
export const query = useQuery<Partial<LibrarySize>>({
  orderByColumn: "send_time",
  isAsc: "desc",
  mediaId: ""
});

// 已选中的元素数组
export const keys = ref<string[]>([]);

export const queueGroup = useTable();

export const queueQuery = useQuery();
