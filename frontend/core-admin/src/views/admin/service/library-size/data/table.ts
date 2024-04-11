import type { SystemSize } from "@/api/service/size/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const sizeTable = ref<TableConfig<SystemSize>>({
  // 这里根据实际情况修改
  // 作用：勾选的唯一标识
  rowKey: "",
  data: [],
  loading: false
});
// 查询阐述
interface sizeQuery {}
// 查询参数
export const sizeQuery = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  width: undefined,
  height: undefined
});

// 已选中的元素数组
export const sizeKeys = ref<string[]>([]);
