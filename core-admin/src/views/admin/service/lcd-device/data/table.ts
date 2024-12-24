import { LibrarySize } from "@/api/service/library/types";
import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { useQuery } from "@/hook/useTableConfig";
import { TableConfig } from "@/interface/http/IAxios";

export const table = ref<TableConfig<LibrarySize>>({
  rowKey: "mediaId",
  data: [],
  loading: false
});
let queryObj = {
  mType: ["0", "1", "2", "3", "4", "5"],
  keyword: "",
  scope: ENUM_DATA_SCOPE.ALL,
  status: "0"
};
// 查询参数
export const query = useQuery({ ...queryObj });

// 已选中的元素数组
export const keys = ref<string[]>([]);
export const librarySizeOptions = ref<any[]>([]);
export const resolutionList = ref();
export const labelOptions = ref();

export const resetQuery = () => {
  query.value.keyword = "";
};
