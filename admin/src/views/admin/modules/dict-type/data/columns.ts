import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '字典名称',
    dataIndex: 'dictName',
  },
  {
    title: '字典类型',
    dataIndex: 'dictType',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
