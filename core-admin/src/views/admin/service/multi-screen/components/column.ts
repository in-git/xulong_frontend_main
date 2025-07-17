import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "名称",
    dataIndex: "name",
    width: 200
  },
  {
    title: "联屏数量",
    dataIndex: "num",
    width: 200
  },
  {
    title: "资源",
    dataIndex: "resource",
    width: 450
  },
  {
    title: "操作",
    dataIndex: "operation",
    width: 150
  }
];

export default { columns };
