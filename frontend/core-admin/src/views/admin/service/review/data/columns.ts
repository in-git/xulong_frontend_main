import { TableColumnData } from "@arco-design/web-vue";

export default [
  {
    title: "名称",
    dataIndex: "name"
  },
  {
    title: "URI",
    dataIndex: "uri"
  },
  {
    title: "文件大小",
    dataIndex: "bytes"
  },
  {
    title: "状态",
    dataIndex: "status"
  },
  {
    title: "部门ID",
    dataIndex: "deptId"
  },
  {
    title: "大小ID",
    dataIndex: "sizeId"
  },
  {
    title: "原因",
    dataIndex: "reason"
  },
  {
    title: "创建者",
    dataIndex: "createBy"
  },
  {
    title: "创建时间",
    dataIndex: "createTime"
  },
  {
    title: "操作",
    dataIndex: "optional"
  }
] as TableColumnData[];
