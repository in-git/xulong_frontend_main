import { TableColumnData } from "@arco-design/web-vue";

const columns: Array<TableColumnData> = [
  {
    title: "商品名称",
    dataIndex: "goodsName"
  },
  {
    title: "会员价",
    dataIndex: "memberPrice"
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
