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

const query: IQueryParams = {
  pageNum: 1,
  pageSize: 20,
  total: 0,
  sizeId: "",
  scope: "3",
  name: "",
  type: "",
  orderByColumn: "res_id",
  isAsc: "desc"
};
export const libraryQuery = ref<IQueryParams>({
  ...query
});
export const librarySizeData = ref<SelectOption[]>([]);
export const resetQuery = () => {
  libraryQuery.value = {
    ...query
  };
};
