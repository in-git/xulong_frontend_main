import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "广告名称",
    dataIndex: "name"
  },
  {
    title: "尺寸",
    dataIndex: "publicizeSize"
  },
  {
    title: "素材大小（字节）",
    dataIndex: "materialsBytes"
  },
  {
    title: "类型",
    dataIndex: "type"
  },
  {
    title: "发布状态",
    dataIndex: "publishStatus"
  },
  {
    title: "部门ID",
    dataIndex: "deptId"
  },
  {
    title: "操作",
    dataIndex: "operation"
  }
];
export default { columns };
