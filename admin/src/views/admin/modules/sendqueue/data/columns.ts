import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '批次',
    dataIndex: 'batchName',
  },
  {
    title: '触发类型',
    dataIndex: 'triggerType',
  },
  {
    title: '门店',
    dataIndex: 'storeName',
  },
  {
    title: '下发时间',
    dataIndex: 'createTime',
  },
  {
    title: '总数',
    dataIndex: 'total',
  },
  {
    title: '进度',
    dataIndex: 'progress',
  },
  {
    title: '超时|成功|等待',
    dataIndex: 'status',
  },
  {
    title: '操作',
    dataIndex: 'actions',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
