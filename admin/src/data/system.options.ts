import { IS_ENUM, QUERY_SCOPE, STATUS_ENUM } from '@/enum/system';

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

export const scopeOptions = [
  {
    label: '所有',
    value: QUERY_SCOPE.ALL,
  },
  {
    label: '仅自己',
    value: QUERY_SCOPE.SELF,
  },
  {
    label: '仅下级',
    value: QUERY_SCOPE.CHILD,
  },
  {
    label: '所有下级',
    value: QUERY_SCOPE.ALL_CHILD,
  },
];
