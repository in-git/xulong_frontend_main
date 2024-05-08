import type { IQuery } from '@/api/config/types';
import { listPriceTag } from '@/api/modules/ink/tag/tag';
import type { Tag } from '@/api/modules/ink/tag/types';
import { tableLoading } from '@/data/table/config';
import type { DefaultColumn } from '@/types/management';
import { EditOutlined, HistoryOutlined, SendOutlined } from '@ant-design/icons-vue';
import type { Key } from 'ant-design-vue/es/table/interface';
import { openTagForm, tagForm } from '../form/data';

export const tagColumns: DefaultColumn = [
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
    width: 180,
    default: true,
  },
  { title: '商品', dataIndex: 'goodsName', key: 'goodsName', default: true },
  { title: '店名', dataIndex: 'storeName', key: 'storeName', default: true },
  {
    title: '价签尺寸',
    dataIndex: 'resolutionDesc',
    key: 'resolutionDesc',
    default: true,
  },
  { title: '信号', dataIndex: 'rssi', key: 'rssi', width: 140 },
  {
    title: '刷新次数',
    dataIndex: 'refreshTimes',
    key: 'refreshTimes',
  },
  {
    title: '剩余电量',
    dataIndex: 'soc',
    key: 'soc',
    sorter: {},
    width: 140,
    default: true,
  },
  { title: '绑定时间', dataIndex: 'bindingTime', key: 'bindingTime', default: true, width: 160 },
  { title: '价签颜色', dataIndex: 'tagColor', key: 'tagColor', default: true, width: 100 },
  { title: '绑定模式', dataIndex: 'bindMode', key: 'bindMode' },
  { title: '区域', dataIndex: 'location', key: 'location' },
  { title: '基站名称', dataIndex: 'stationName', key: 'stationName' },

  { title: '条形码', dataIndex: 'barcode', key: 'barcode', default: true },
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
    width: 84,
    default: true,
  },
];

type Query = { mType: number[]; keyword: string; scope: '0' | '1' | '2' | '3' | string };

const queryObj: IQuery<Query> = {
  pageNum: 1,
  total: 0,
  isAsc: 'desc',
  // 4 represents location.
  mType: [0, 1, 2, 3, 4, 5],
  orderByColumn: 'tag_code',
  keyword: '',
  scope: '3',
  pageSize: 20,
};
export const tagQuery = ref<IQuery<Query>>({
  ...queryObj,
});
export const tagKeys = ref<Key[]>([]);

export const resetTagQuery = () => {
  tagQuery.value = {
    ...queryObj,
  };
};

export const tagData = ref<Tag[]>([]);
export const loadTagData = async () => {
  tableLoading.value = true;
  const { data } = await listPriceTag(tagQuery.value);
  tagData.value = data.rows;
  tagQuery.value.total = data.total;
  tableLoading.value = false;
};

export const tagMenus = [
  {
    title: 'Send',
    icon: markRaw(SendOutlined),
    action(tag: Tag) {},
  },
  {
    title: 'Edit',
    icon: markRaw(EditOutlined),
    action(tag: Tag) {
      tagForm.value = tag;
      openTagForm();
    },
  },
  {
    title: 'record',
    icon: markRaw(HistoryOutlined),
    action(tag: Tag) {},
  },
];
