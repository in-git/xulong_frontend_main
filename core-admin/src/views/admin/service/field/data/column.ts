import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "字段名", dataIndex: "fieldName" },
  { title: "店名", dataIndex: "storeName" },
  { title: "使用状态", dataIndex: "status", slotName: "status" },
  {
    title: "操作",
    dataIndex: "operation",
    slotName: "operation",
    fixed: "right",
    width: 160
  }
];

export default { columns };
