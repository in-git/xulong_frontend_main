import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: '门店名称', dataIndex: 'storeName' },
  { title: '门店管理者', dataIndex: 'storeManager' },
  { title: '联系电话', dataIndex: 'telephone' },
  { title: '门店设备数', dataIndex: 'equipmentCount' },
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '编码', dataIndex: 'storeNo' },
  { title: '账号', dataIndex: 'user.userName' },
  // { title: "ID", dataIndex: "id" },
  { title: '操作', dataIndex: 'operation', width: 180 },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
