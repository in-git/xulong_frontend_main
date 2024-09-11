import type { TableColumnType } from 'ant-design-vue';
const stationColumns = [
  { title: '基站编码', dataIndex: 'stationNum' },
  { title: '基站IP', dataIndex: 'stationIp' },
  { title: '操作', dataIndex: 'operation' },
];
const columns: TableColumnType[] = [
  { title: '基站名称', dataIndex: 'stationName' },
  { title: '状态', dataIndex: 'status' },
  { title: '店名', dataIndex: 'storeName' },
  { title: '发送次数', dataIndex: 'sendTimes' },
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '基站编码', dataIndex: 'stationNum' },
  { title: '版本', dataIndex: 'fwVersion' },
  {
    title: '操作',
    dataIndex: 'operation',
    fixed: 'right',
    width: 180,
  },
];
const columnsRef = ref(columns);

export { columns, columnsRef, stationColumns };
