import type { IQuery } from '@/api/config/types';
import type { TableColumnType } from 'ant-design-vue';

export const tagColumns: Array<TableColumnType> = [
  {
    title: '价签图片',
    dataIndex: 'imgSrc',
    width: 120,
    key: 'imgSrc',
    ellipsis: true,
  },
  {
    title: '价签编码',
    dataIndex: 'tagCode',
    key: 'tagCode',
  },
  { title: '店名', dataIndex: 'storeName', key: 'storeName' },
  {
    title: '价签状态',
    dataIndex: 'status',
    key: 'status',
  },
  {
    title: '价签尺寸',
    dataIndex: 'resolutionDesc',
    key: 'resolutionDesc',
  },
  { title: '信号', dataIndex: 'rssi', key: 'rssi' },
  {
    title: '刷新次数',
    dataIndex: 'refreshTimes',
    key: 'refreshTimes',
  },
  { title: '剩余电量', dataIndex: 'soc', key: 'soc' },
  { title: '绑定时间', dataIndex: 'bindingTime', key: 'bindingTime' },
  { title: '价签颜色', dataIndex: 'tagColor', key: 'tagColor' },
  { title: '绑定模式', dataIndex: 'bindMode', key: 'bindMode' },
  { title: '区域', dataIndex: 'location', key: 'location' },
  { title: '基站名称', dataIndex: 'stationName', key: 'stationName' },
  { title: '商品', dataIndex: 'goodsName', key: 'goodsName' },
  { title: '条形码', dataIndex: 'barcode', key: 'barcode' },
  { title: '模板名称', dataIndex: 'templateName', key: 'templateName' },
  {
    title: '摄氏温度',
    dataIndex: 'centigrade',
    key: 'centigrade',
  },
  {
    title: '升级状态',
    dataIndex: 'upgraded',
    key: 'upgraded',
  },
  { title: '固件版本', dataIndex: 'fwVersion', key: 'fwVersion' },
  {
    title: '操作',
    dataIndex: 'optional',
    fixed: 'right',
    align: 'center',
    key: 'optional',
  },
];
export const tagQuery = ref<IQuery>({
  pageNum: 1,
  total: 0,
  isAsc: 'asc',
  // 4 represents location.
  mType: [0, 1, 2, 3, 4, 5],
  orderByColumn: 'tag_code',
  keyword: '',
  scope: 3,
});
