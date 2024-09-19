import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: 'ID',
    dataIndex: 'id',
  },
  {
    title: '颜色',
    dataIndex: 'color',
  },
  {
    title: '缩放比例',
    dataIndex: 'scale',
  },
  {
    title: 'DPI',
    dataIndex: 'dpi',
  },
  {
    title: '是否翻转',
    dataIndex: 'flip',
  },
  {
    title: '描述',
    dataIndex: 'description',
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
