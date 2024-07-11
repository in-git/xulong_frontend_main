import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "主题名称",
    dataIndex: "themeName"
  },
  {
    title: "主题边框",
    dataIndex: "themeBord"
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
    title: "预览图",
    dataIndex: "imgSrc"
  },
  {
    title: "操作",
    dataIndex: "operation"
  }
];

export default { columns };
