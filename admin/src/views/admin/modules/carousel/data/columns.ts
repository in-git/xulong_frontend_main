import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '图片',
    dataIndex: 'picture',
  },
  {
    title: '链接URL',
    dataIndex: 'link',
  },
  {
    title: '链接类型',
    dataIndex: 'linkTarget',
  },
  {
    title: '开始时间',
    dataIndex: 'beginTime',
  },
  {
    title: '结束时间',
    dataIndex: 'endTime',
  },
  {
    title: '启用状态',
    dataIndex: 'enable',
  },
  {
    title: '排序',
    dataIndex: 'sort',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
