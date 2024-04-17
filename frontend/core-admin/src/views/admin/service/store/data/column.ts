import { TableColumnData } from "@arco-design/web-vue";

const columns: TableColumnData[] = [
  { title: "门店名称", dataIndex: "storeName" },
  { title: "门店管理者", dataIndex: "storeManager" },
  { title: "联系电话", dataIndex: "telephone" },
  { title: "门店设备数", dataIndex: "equipmentCount" },
  { title: "创建时间", dataIndex: "createTime" },
  { title: "编码", dataIndex: "storeNo" },
  { title: "用户名", dataIndex: "user.userName" },
  // { title: "ID", dataIndex: "id" },
  { title: "操作", dataIndex: "operation", width: 180 }
];

export default { columns };
