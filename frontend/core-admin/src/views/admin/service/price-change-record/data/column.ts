import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { dataIndex: "recordId", title: "记录ID" },
  { dataIndex: "goodsName", title: "商品名称" },
  { dataIndex: "platform", title: "平台" },
  { dataIndex: "rawData", title: "原始数据" },
  { dataIndex: "postData", title: "提交数据" },
  { dataIndex: "deptId", title: "部门ID" },
  { dataIndex: "username", title: "用户名" }
];

export default { columns };
