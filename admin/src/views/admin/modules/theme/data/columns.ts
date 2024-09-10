import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: 'id', dataIndex: 'themeId' },
  {
    title: '主题名称',
    dataIndex: 'themeName',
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
    title: '预览图',
    dataIndex: 'imgSrc',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
