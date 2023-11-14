import translate from '@/hook/useTranslate';

const t = translate('价签管理');

// eslint-disable-next-line import/prefer-default-export
export const conditionOptions = [
  {
    label: t.value['商品名称'],
    value: 0,
  },
  {
    label: t.value['模板名称'],
    value: 1,
  },
  {
    label: t.value['基站名称'],
    value: 2,
  },
  {
    label: t.value['价签编码'],
    value: 3,
  },
  {
    label: t.value['区域'],
    value: 4,
  },
  {
    label: t.value['条形码'],
    value: 5,
  },
];
