import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "分类名称",
    dataIndex: "categoryName",
    align: "center"
  },
  {
    title: "操作",
    dataIndex: "operation",
    align: "center"
  }
];

export default { columns };
