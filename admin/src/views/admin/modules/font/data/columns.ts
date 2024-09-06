import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '名称',
    dataIndex: 'name',
  },
  {
    title: '路径',
    dataIndex: 'path',
  },
  {
    title: '操作',
    dataIndex: 'optional',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
