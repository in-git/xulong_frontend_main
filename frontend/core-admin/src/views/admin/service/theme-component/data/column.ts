import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "模板名称", dataIndex: "templateName" },
  {
    title: "主/副",
    dataIndex: "major"
  },
  { title: "图片", dataIndex: "imgSrc" },
  { title: "比例", dataIndex: "scale" },
  { title: "操作", dataIndex: "operation" }
];

export default { columns };
