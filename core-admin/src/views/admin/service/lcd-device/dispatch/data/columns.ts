import { TableColumnData } from "@arco-design/web-vue";

const columns: Array<TableColumnData> = [
  {
    title: "商品名称",
    dataIndex: "goodsName"
  },
  {
    title: "零售价",
    dataIndex: "retailPrice",
    key: "retailPrice"
  },
  {
    title: "计价单位",
    dataIndex: "salesUnit"
  },
  {
    title: "",
    dataIndex: "operational"
  }
];
export default columns;
