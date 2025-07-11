import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "名称",
    dataIndex: "categoryName",
    width: 150
  },
  {
    title: "联屏数量",
    dataIndex: "screenCount",
    width: 100,
    render: (data: any) => (data.record.cellData === "0" ? "启用" : "停用")
  },
  {
    title: "视频",
    dataIndex: "src",
    width: 150
  }
];

export default { columns };
