import { IUser } from "@/api/service/user/types";
import { IQueryParams, TableConfig } from "@/interface/http/IAxios";
import { ref } from "vue";

export const tableData = ref<TableConfig<IUser>>({
  rowKey: "userId",
  data: [],
  loading: false
});

// 查询参数
export const userQuery = ref<IQueryParams>({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  userName: "",
  phonenumber: "",
  nickName: "",
  orderByColumn: "user_id",
  isAsc: "desc"
});

// 已选中的元素数组
export const keys = ref<string[]>([]);
