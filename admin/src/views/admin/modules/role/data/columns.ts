import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '角色名称',
    dataIndex: 'roleName',
  },
  {
    title: '操作',
    dataIndex: 'operation',
    width: 120,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
