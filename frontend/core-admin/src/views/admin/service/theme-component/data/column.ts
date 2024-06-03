import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "比例", dataIndex: "scale" },
  { title: "图片", dataIndex: "imgSrc" },
  { title: "分辨率ID", dataIndex: "resolutionId" },
  { title: "模板ID", dataIndex: "templateId" },
  { title: "模板名称", dataIndex: "templateName" },
  { title: "模板数据", dataIndex: "templateData" }
];

export default { columns };
