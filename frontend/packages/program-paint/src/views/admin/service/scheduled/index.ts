import { Goods } from '@/api/service/goods/types';
import translate from "@/hook/useTranslate";
import { ref } from "vue";
import { Statistics } from './types';

const t = translate("定时任务");
export const weeks = [
  {
    label: "星期一",
    value: "",
  },
  {
    label: "星期二",
    value: "",
  },
  {
    label: "星期三",
    value: "",
  },
  {
    label: "星期四",
    value: "",
  },
  {
    label: "星期伍",
    value: "",
  },
  {
    label: "星期六",
    value: "",
  },
  {
    label: "星期天",
    value: "",
  },
];
type vk = {
  value: any;
  label: string;
};

export const selectedKeys = ref<string[]>([]);
export const form = ref({
  visible: false,
  deptId: "",
  status: "0",
  id: "",
  name: "",
  type: "0",
  startTime: "",
  endTime: "",
  work: [] as string[],
  rangeTime: [] as string[],
  rangDate: [] as string[],
  date: "",
  fields: [
    { value: 1, label: "retailPrice" },
    { value: 1, label: "memberPrice" },
    { value: 1, label: "salePrice" },
  ] as vk[],
});

export const resetForm = () => {
  form.value = {
    visible: false,
    deptId: "",
    date: "",
    status: "0",
    id: "",
    name: "",
    type: "1",
    startTime: "",
    endTime: "",
    work: [] as string[],
    rangeTime: [] as string[],
    rangDate: [] as string[],
    fields: [
      { value: 1, label: "retailPrice" },
      { value: 1, label: "memberPrice" },
      { value: 1, label: "salePrice" },
    ] as vk[],
  };
};
export const planOptions = [
  {
    label: t.value["单次"],
    value: "0",
  },
  {
    label: t.value["每天"],
    value: "1",
  },
  {
    label: t.value["自定义日期"],
    value: "2",
  },
  {
    label: t.value["星期"],
    value: "3",
  },
];
export const getType = (type: string) => {
  return planOptions.find((e) => {
    if (e.value === type) {
      return e;
    }
  });
};
export const goodsList = ref<Goods[]>([]);

export const statistics =ref<Statistics>({
  count: 0,
  desc: '',
  resolutionId: ''
})