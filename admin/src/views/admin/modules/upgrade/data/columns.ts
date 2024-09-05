import type { TableColumnType } from 'ant-design-vue';

const columns: TableColumnType[] = [
  {
    dataIndex: 'tagCode',
    title: '标签代码',
  },
  {
    dataIndex: 'stationNum',
    title: '站点号',
  },
  {
    dataIndex: 'sendTime',
    title: '发送时间',
  },
  {
    dataIndex: 'doneTime',
    title: '完成时间',
  },
  {
    dataIndex: 'retryTimes',
    title: '重试次数',
  },
  {
    dataIndex: 'fwVersion',
    title: '固件版本',
  },
  {
    dataIndex: 'fwTarget',
    title: '固件目标',
  },
  {
    dataIndex: 'status',
    title: '状态',
  },
  {
    dataIndex: 'operator',
    title: '操作员',
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef };
