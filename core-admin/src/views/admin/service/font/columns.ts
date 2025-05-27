import { TableColumnData } from "@arco-design/web-vue";

export const columns: TableColumnData[] = [
  {
    title: "名称",
    dataIndex: "name"
  },
  {
    title: "路径",
    dataIndex: "path"
  },
  {
    title: "操作",
    dataIndex: "optional",
    slotName: "optional"
  }
];
