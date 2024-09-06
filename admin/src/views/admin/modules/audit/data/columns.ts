import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: 'UID', dataIndex: 'uid' },
  { title: 'Platform', dataIndex: 'platform' },
  { title: 'Extend Params', dataIndex: 'extendParams' },
  { title: '状态', dataIndex: 'status' },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
