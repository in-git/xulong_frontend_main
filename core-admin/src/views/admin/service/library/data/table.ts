import { Library, LibrarySize } from "@/api/service/library/types";
import { TableConfig } from "@/interface/http/IAxios";

export const queryObj = {
  name: "",
  type: "",
  share: "0",
  orderByColumn: "res_id",
  word: "",
  sizeId: ""
};
export const libraryKeys = ref();

export const libraryTable = ref<TableConfig<Library>>({
  data: [],
  loading: false,
  rowKey: ""
});
export const libraryQuery = useQuery({
  ...queryObj
});
export const librarySizeData = ref<LibrarySize[]>([]);
