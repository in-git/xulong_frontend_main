import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "宽度", dataIndex: "width" },
  { title: "高度", dataIndex: "height" },
  { title: "描述", dataIndex: "description" },
  { title: "DPI", dataIndex: "dpi" },
  { title: "缩放", dataIndex: "scale" },
  { title: "颜色", dataIndex: "color" },
  { title: "模式", dataIndex: "mode" },
  { title: "Code", dataIndex: "code" },
  { title: "旋转", dataIndex: "toRotate" },
  { title: "ID", dataIndex: "resolutionId" },
  {
    title: "操作",
    dataIndex: "operation"
  }
];

export default { columns };
