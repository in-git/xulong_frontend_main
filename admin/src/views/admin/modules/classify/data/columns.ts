import type { TableColumnType } from 'ant-design-vue';

const columns: any[] = [
  {
    title: '分类名称',
    dataIndex: 'categoryName',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
