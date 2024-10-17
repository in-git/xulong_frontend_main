import { ENUM_DATA_SCOPE } from "@/enum/system.enum";
import { IQuery, TableConfig } from "@/interface/http/IAxios";
import { getTableConfig } from "@/store/modules/system/system.utils";
import { computed, ref } from "vue";

export default (columns: Array<any>) => {
  const comTableConfig = computed(() => {
    return getTableConfig().value;
  });
  const loading = ref(true);
  const initColumns = (): any => {
    return columns.map((item) => {
      return {
        fixed: true,
        ellipsis: true,
        tooltip: true,
        align: "center",
        columnResizable: true,
        slotName: item.dataIndex,
        ...item
      };
    });
  };
  /* 已经选择的值 */
  const selectedKeys = ref<string[]>([]);

  const rowSelection = ref({
    showCheckedAll: true,
    type: "checkbox",
    onlyCurrent: false
  } as any);
  const tableConfig = ref({
    pageSize: 10,
    total: 0,
    current: 1
  });
  return {
    comTableConfig,
    tableConfig,
    rowSelection,
    selectedKeys,
    loading,
    initColumns
  };
};

export const useQuery = <T>(query?: Partial<IQuery> | T): Ref<IQuery<T>> => {
  const obj: IQuery = {
    pageSize: 20,
    pageNum: 1,
    total: 0,
    isAsc: "desc",
    scope: ENUM_DATA_SCOPE.THIS_SHOP
  };
  // @ts-ignore
  return ref({
    ...Object.assign(obj, query)
  });
};
export const useTable = <T>(config?: Partial<TableConfig<T>>): Ref<TableConfig<T>> => {
  const data: TableConfig<T> = {
    data: [],
    loading: false,
    rowKey: ""
  };
  // @ts-ignore
  return ref(Object.assign(data, config));
};
