import { TableColumnData } from "@arco-design/web-vue";

export const columns: TableColumnData[] = [
  {
    title: "ID",
    dataIndex: "id"
  },
  {
    title: "字典名称",
    dataIndex: "dictName"
  },
  {
    title: "字典类型",
    dataIndex: "dictType"
  },
  {
    title: "操作",
    dataIndex: "operation"
  }
];

export default { columns };
