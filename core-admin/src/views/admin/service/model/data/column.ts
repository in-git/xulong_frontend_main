import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "ID",
    dataIndex: "id"
  },
  {
    title: "颜色",
    dataIndex: "color"
  },
  {
    title: "缩放比例",
    dataIndex: "scale"
  },
  {
    title: "DPI",
    dataIndex: "dpi"
  },
  {
    title: "是否翻转",
    dataIndex: "flip"
  },
  {
    title: "描述",
    dataIndex: "description"
  },
  {
    title: "宽度",
    dataIndex: "width"
  },
  {
    title: "高度",
    dataIndex: "height"
  },
  {
    title: "操作",
    dataIndex: "operation"
  }
];

export default { columns };
