import { IS_ENUM, STATUS_ENUM } from '@/enum/system';

export const isOptions = [
  {
    label: '是',
    value: IS_ENUM.IS,
  },
  {
    label: '否',
    value: IS_ENUM.NOT,
  },
];

export const statusOptions = [
  {
    label: '正常',
    value: STATUS_ENUM.NORMAL,
  },
  {
    label: '禁用',
    value: STATUS_ENUM.DISABLE,
  },
];
