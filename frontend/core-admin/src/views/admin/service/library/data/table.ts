import { Library } from "@/api/service/library/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { SelectOption } from "@arco-design/web-vue";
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
  share: "",
  orderByColumn: "res_id",
  isAsc: "desc"
});
export const librarySizeData = ref<SelectOption[]>([]);
