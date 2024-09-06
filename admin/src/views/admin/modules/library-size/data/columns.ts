import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '描述',
    dataIndex: 'sizeDesc',
  },
  {
    title: '宽度',
    dataIndex: 'width',
  },
  {
    title: '高度',
    dataIndex: 'height',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
