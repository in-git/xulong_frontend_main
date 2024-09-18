import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '名称',
    dataIndex: 'name',
  },
  {
    title: 'URI',
    dataIndex: 'uri',
    width: 300,
  },
  {
    title: '文件大小',
    dataIndex: 'bytes',
  },
  {
    title: '状态',
    dataIndex: 'status',
  },
  {
    title: '原因',
    dataIndex: 'reason',
  },
  {
    title: '创建者',
    dataIndex: 'createBy',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '操作',
    dataIndex: 'operation',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
