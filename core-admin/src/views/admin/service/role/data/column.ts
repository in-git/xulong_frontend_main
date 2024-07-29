import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  {
    title: "角色名称",
    dataIndex: "roleName"
  },
  {
    title: "权限字符",
    dataIndex: "roleKey"
  },
  {
    title: "操作",
    dataIndex: "operation",
    slotName: "operation"
  }
];

export default { columns };
