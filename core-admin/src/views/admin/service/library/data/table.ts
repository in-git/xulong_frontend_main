import { Library, LibrarySize } from "@/api/service/library/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const libraryKeys = ref();

export const libraryTable = ref<TableConfig<Library>>({
  data: [],
  loading: false,
  rowKey: ""
});

export const libraryQuery = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 20,
  total: 0,
  sizeId: "",
  scope: "3",
  name: "",
  type: "",
  share: "0",
  orderByColumn: "res_id",
  isAsc: "desc",
  word: ""
});
export const librarySizeData = ref<LibrarySize[]>([]);
