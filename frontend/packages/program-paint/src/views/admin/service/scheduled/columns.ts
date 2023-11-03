import { TransferItem } from '@arco-design/web-vue/es/transfer/interface';
import { TableColumnData } from '@arco-design/web-vue';
import { computed } from 'vue';
import translate from '@/hook/useTranslate';

const tg = translate('商品信息');
const t = translate('定时任务');
const tc = translate('公共模块');

export const columns: TableColumnData[] = [
  {
    title: t.value['任务名称'],
    dataIndex: 'name',
  },
  {
    title: t.value['任务类型'],
    dataIndex: 'type',
    width: 120,
    align: 'center',
  },
  {
    title: t.value['开始时间'],
    dataIndex: 'start',
  },
  {
    title: t.value['结束时间'],
    dataIndex: 'stop',
  },
  {
    title: t.value['状态'],
    dataIndex: 'status',
    slotName: 'status',
  },
  // {
  //   title: "ID",
  //   dataIndex: "id",
  // },
  {
    title: tc.value['操作'],
    dataIndex: 'actions',
    slotName: 'actions',
  },
];
export const goodColumns = [
  {
    title: tg.value['商品名称'],
    dataIndex: 'goodsName',
    slotName: 'goodsName',
  },
  {
    title: tg.value['条形码'],
    dataIndex: 'barCode',
  },
  {
    title: tg.value['零售价'],
    dataIndex: 'retailPrice',
  },
];

export const transferColumns = computed((): TransferItem[] => {
  return columns.map((e: any) => {
    return {
      label: e.title,
      value: e.dataIndex,
      disabled: false,
    };
  });
});
