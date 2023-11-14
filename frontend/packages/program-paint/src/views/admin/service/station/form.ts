import { Station } from '@/api/service/station/types';
import { ref } from 'vue';

export const columns = [
  { title: '基站名称', dataIndex: 'stationName' },
  { title: '状态', dataIndex: 'status', slotName: 'status' },
  { title: '信号范围内价签', dataIndex: 'rangeTag' },
  { title: '店名', dataIndex: 'storeName' },
  { title: '发送次数', dataIndex: 'sendTimes' },
  // { title: "基站ID", dataIndex: "stationId" },
  { title: '创建时间', dataIndex: 'createTime' },
  { title: '基站编码', dataIndex: 'stationNum' },
  // { title: "基站IP", dataIndex: "stationIp" },
  { title: '版本', dataIndex: 'fwVersion' },
  // { title: "MAC地址", dataIndex: "mac" },
  {
    title: '操作',
    dataIndex: 'optional',
    slotName: 'optional',
    fixed: 'right',
    width: 150,
  },
];

export const showStation = ref(false);

const formObject: Station = {
  stationId: '',
  stationNum: '',
  stationName: '',
  stationIp: '',
  mac: '',
  status: '',
  deptId: '',
  rangeTag: 0,
  sendTimes: 0,
  createTime: '',
  retainSend: 0,
};
/* 表单元素 */
export const form = ref<Station>({
  ...formObject,
});
export const newStationColumns = [
  { title: '基站编码', dataIndex: 'stationNum' },
  { title: '基站IP', dataIndex: 'stationIp' },
  { title: '操作', dataIndex: 'option' },
];
export const resetForm = () => {
  form.value = {
    ...formObject,
  };
};
