import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "比例", dataIndex: "scale" },
  { title: "图片", dataIndex: "imgSrc" },
  { title: "模板名称", dataIndex: "templateName" },
  { title: "操作", dataIndex: "operation" }
];

export default { columns };
