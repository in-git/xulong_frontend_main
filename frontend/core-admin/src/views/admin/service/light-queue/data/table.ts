import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const lightQueueKeys = ref<number[]>([]);
export const lightQueueQuery = ref<IQueryParams>({
  pageNum: 0,
  pageSize: 0,
  total: 0
});
export const lightQueueTable = ref<TableConfig<any>>({
  data: [],
  loading: false,
  rowKey: ""
});
