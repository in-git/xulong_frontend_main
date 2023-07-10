import { ref } from "vue";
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

export const form = ref({
  visible: false,
  name: "",
  type: "1",
  startTime: "",
  endTime: "",
  work: "",
  rangeTime:[],
  rangDate:[],
  posts: [
    { value: "", label: "零售价", key: "retailPrice" },
    { value: "", label: "会员价", key: "memberPrice" },
    { value: "", label: "促销价", key: "salePrice" },
  ],
  goods: [],
});
export const planOptions = [
  {
    label: "每天",
    value: "1",
  },
  {
    label: "开始-结束",
    value: "2",
  },
  {
    label: "周期",
    value: "3",
  },
  {
    label: "每天循环",
    value: "4",
  },
];
