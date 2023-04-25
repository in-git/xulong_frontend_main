import translate from "@/hook/useTranslate";

const t = translate("公共模块");
export const getBindMode = (flag: boolean) => {
  return flag ? t.value["自动"] : t.value["手动"];
};
export const isOnline = (flag: string) => {
  let statusList: any = {
    1: t.value["离线"],
    0: t.value["在线"],
  };
  return statusList[flag];
};
export const getBoolean = (num: number) => {
  return num !== 0 ? t.value["是"] : t.value["否"];
};
export const getQueueStatus = (status: number) => {
  let statusList: any = {
    // 0: {
    //   text: t.value["加入队列"],
    //   color:"gray"
    // },
    1: {
      text: t.value["待更新"],
      color: "gray",
    },
    2: {
      text: t.value["更新中"],
      color: "gray",
    },
    3: {
      text: t.value["已更新"],
      color: "#90e0ef",
    },
    4: {
      text: t.value["已过期"],
      color: "#c1121f",
    },
    5: {
      text: t.value["已完成"],
      color: "green",
    },
  };
  return statusList[status];
};
