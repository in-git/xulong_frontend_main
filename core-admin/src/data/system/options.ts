export const triggerOptions = [
  {
    label: "全部",
    value: ""
  },
  {
    label: "准备就绪",
    value: "0"
  },
  {
    label: "待更新",
    value: "1"
  },
  {
    label: "更新中",
    value: "2"
  },
  {
    label: "已更新",
    value: "3"
  },
  {
    label: "任务超时",
    value: "4"
  },
  {
    label: "已被删除",
    value: "5"
  }
];
export const globalOptions = ref<Record<string, any>>({});

export const onlineOptions = [
  {
    label: "全部",
    value: ""
  },
  {
    label: "在线",
    value: "0"
  },
  {
    label: "离线",
    value: "1"
  }
];
