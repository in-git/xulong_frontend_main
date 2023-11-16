import { ref } from 'vue';

export type ITime = {
  time: 'day' | 'hover' | 'min';
  value: number;
};
export type ITimeList = {
  label: string;
  value: ITime;
};
export const reissueTimeList = ref<ITimeList[]>([
  {
    label: '1小时内',
    value: {
      time: 'hover',
      value: 1,
    },
  },
  {
    label: '3小时内',
    value: {
      time: 'hover',
      value: 3,
    },
  },
  {
    label: '1天内',
    value: {
      time: 'day',
      value: 1,
    },
  },
  {
    label: '7天内',
    value: {
      time: 'day',
      value: 7,
    },
  },
]);
