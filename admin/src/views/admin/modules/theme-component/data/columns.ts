import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  { title: '模板名称', dataIndex: 'templateName' },
  {
    title: '主/副',
    dataIndex: 'major',
  },
  { title: '图片', dataIndex: 'imgSrc' },
  { title: '比例', dataIndex: 'scale' },
  { title: '操作', dataIndex: 'operation' },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
