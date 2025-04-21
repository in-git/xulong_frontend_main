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
export const reviewStatusList = [
  {
    title: "素材可用",
    color: "green",
    status: "0"
  },
  {
    title: "正在审核",
    color: "orange ",
    status: "1"
  },
  {
    title: "驳回",
    color: "red",
    status: "2"
  }
];
export const mediaTypeOptions = [
  {
    label: "图片",
    value: "0"
  },
  {
    label: "视频",
    value: "1"
  },
  {
    label: "字体",
    value: "2"
  },
  {
    label: "文档",
    value: "3"
  },
  {
    label: "归档",
    value: "4"
  },
  {
    label: "其他",
    value: "5"
  }
];

export const storeOptions = [
  {
    label: "OSS",
    value: "0"
  },
  {
    label: "本地",
    value: "1"
  }
];

export const reviewOptions = reviewStatusList.map((e) => {
  return {
    label: e.title,
    value: e.status
  };
});
