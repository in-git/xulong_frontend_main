import translate from "@/hook/useTranslate";

const t = translate("公共模块");

export const getBindMode = (flag: string) => {
  return flag === "0" ? t.value["自动"] : t.value["手动"];
};

export const isOnline = (flag: string) => {
  const statusList: any = {
    1: t.value["离线"],
    0: t.value["在线"]
  };
  return statusList[flag];
};
export const getBoolean = (num: string) => {
  return num === "0" ? t.value["是"] : t.value["否"];
};
export const getQueueStatus = (status: number) => {
  const statusList: any = {
    0: {
      text: t.value["准备就绪"],
      color: "gray"
    },
    1: {
      text: t.value["待更新"],
      color: "gray"
    },
    2: {
      text: t.value["更新中"],
      color: "gray"
    },
    3: {
      text: t.value["已更新"],
      color: "green"
    },
    4: {
      text: t.value["任务超时"],
      color: "#c1121f"
    },
    5: {
      text: t.value["已被删除"],
      color: "red"
    }
  };
  return statusList[status];
};

export const errOptions: {
  [key in string]: string;
} = {
  0: "价签不在线",
  1: "无法发送主题",
  2: "网关未响应",
  3: "缓存已过期",
  4: "未绑定基站"
};
export const triggerTypeDict: { [key in string]: string } = {
  "0": "绑定下发",
  "1": "模板更新",
  "2": "商品更新",
  "3": "定时任务",
  "4": "解绑下发"
};
