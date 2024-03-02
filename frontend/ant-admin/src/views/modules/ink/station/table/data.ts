import type { IQuery } from '@/api/config/types';
import { listStation, type Station } from '@/api/modules/ink/station/station';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import type { Key } from 'ant-design-vue/es/table/interface';

export const stationColumns: DefaultColumn = [
  { title: '基站名称', dataIndex: 'stationName', default: true },
  { title: '状态', dataIndex: 'status', default: true },
  { title: '店名', dataIndex: 'storeName', default: true },
  { title: '发送次数', dataIndex: 'sendTimes', default: true },
  // { title: "基站ID", dataIndex: "stationId" },
  { title: '创建时间', dataIndex: 'createTime', default: true },
  { title: '基站编码', dataIndex: 'stationNum', default: true },
  // { title: "基站IP", dataIndex: "stationIp" },
  { title: '版本', dataIndex: 'fwVersion', default: true },
  // { title: "MAC地址", dataIndex: "mac" },
  {
    title: '操作',
    dataIndex: 'optional',
    fixed: 'right',
    width: 180,
  },
];

export const stationQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  //   orderByColumn: 'tag_code',
  pageSize: 20,
});

export const stationData = ref<Station[]>([]);
export const stationKeys = ref<Key[]>([]);
export const loadStationData = async () => {
  tableLoading.value = true;
  const { data } = await listStation(stationQuery.value);
  stationData.value = data.rows;
  stationQuery.value.total = data.total;
  tableLoading.value = false;
};
