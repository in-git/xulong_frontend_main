import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: '用户名', dataIndex: 'userName' },
  { title: '手机号', dataIndex: 'telephone' },
  // { title: "ID", dataIndex: "userId" },
  { title: '昵称', dataIndex: 'nickName' },
  { title: '操作', dataIndex: 'operation' },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
