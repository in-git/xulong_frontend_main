import type { DefaultOptionType } from 'ant-design-vue/es/select';

export const timeOptions: DefaultOptionType[] = [
  {
    label: 'Default',
    value: 10000,
  },
  {
    label: 'Long',
    value: 15000,
  },
  {
    label: 'Short',
    value: 7000,
  },
];
export const baseUrlOptions = [
  {
    label: '128',
    value: 'http://192.168.0.128:9020/epts-api',
  },
  {
    label: '96',
    value: 'http://192.168.0.96:9020/epts-api',
  },
  {
    label: '166',
    value: 'http://192.168.0.166:9020/epts-api',
  },
  {
    label: 'Oversea',
    value: 'http://47.245.103.29:9020/epts-api',
  },
  {
    label: 'China',
    value: 'http://47.104.145.175:9020/epts-api',
  },
];
