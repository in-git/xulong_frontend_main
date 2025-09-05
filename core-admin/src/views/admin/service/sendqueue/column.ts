import { TableColumnData } from "@arco-design/web-vue";

export const groupColumns: TableColumnData[] = [
  {
    title: "",
    dataIndex: "index"
  },
  {
    title: "批次",
    dataIndex: "batchName"
  },
  {
    title: "触发类型",
    dataIndex: "triggerType"
  },
  {
    title: "门店",
    dataIndex: "storeName"
  },
  {
    title: "下发时间",
    dataIndex: "createTime"
  },
  {
    title: "触发源",
    dataIndex: "originDesc",
    key: "originDesc"
  },
  {
    title: "总数",
    dataIndex: "total"
  },
  {
    title: "进度",
    dataIndex: "progress"
  },
  {
    title: "超时|成功|等待",
    dataIndex: "status"
  },
  {
    title: "操作",
    dataIndex: "actions"
  }
];
