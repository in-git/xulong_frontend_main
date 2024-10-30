import { MediaQueue } from "@/api/service/lcd-device/types";
import { useQuery, useTable } from "@/hook/useTableConfig";

export const table = useTable<MediaQueue>();

// 查询参数
export const query = useQuery<Partial<MediaQueue>>({
  orderByColumn: "send_time",
  isAsc: "desc",
  mediaId: ""
});

// 已选中的元素数组
export const keys = ref<string[]>([]);

export const queueGroup = useTable();

export const queueQuery = useQuery({
  history:'1'
});
