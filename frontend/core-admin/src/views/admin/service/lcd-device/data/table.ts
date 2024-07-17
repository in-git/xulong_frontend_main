import { LibrarySize } from "@/api/service/library/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const table = ref<TableConfig<LibrarySize>>({
  rowKey: "mediaId",
  data: [],
  loading: false
});

// 查询参数
export const query = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  mType: ["0", "1", "2", "3"],
  keyword: "",
  scope: "3"
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
export const librarySizeOptions = ref();
export const resolutionList = ref();
export const labelOptions = ref();
