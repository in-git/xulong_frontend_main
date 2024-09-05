import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: '字段名', dataIndex: 'fieldName' },
  { title: '店名', dataIndex: 'storeName' },
  { title: '使用状态', dataIndex: 'status' },
  {
    title: '操作',
    dataIndex: 'operation',
    fixed: 'right',
    width: 200,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
