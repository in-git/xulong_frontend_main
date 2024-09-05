import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    title: '标签代码',
    dataIndex: 'tagCode',
  },
  {
    title: '站点编号',
    dataIndex: 'stationNum',
  },
  {
    title: '轮询次数',
    dataIndex: 'lightTimes',
  },
  {
    title: '发送时间',
    dataIndex: 'sendTime',
  },
  {
    title: '完成时间',
    dataIndex: 'doneTime',
  },
  {
    title: '重试次数',
    dataIndex: 'retryTimes',
  },
  {
    title: '状态',
    dataIndex: 'status',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
