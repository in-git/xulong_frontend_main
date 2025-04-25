const tc = translate("公共模块");
const t = translate("模板模块");
/* 颜色列表 */
export const colorList = [
  {
    label: tc.value["白色"],
    value: "white"
  },
  {
    label: tc.value["黑色"],
    value: "black"
  },
  {
    label: tc.value["红色"],
    value: "red"
  },
  {
    label: tc.value["透明"],
    value: "transparent"
  }
];
/* 闪灯颜色列表 */
export const lightColor = [
  {
    label: tc.value["红色"],
    value: "1"
  },
  {
    label: tc.value["绿色"],
    value: "2"
  },
  {
    label: tc.value["蓝色"],
    value: "3"
  }
];

/* 设备颜色列表 */
export const deviceColorList = [
  {
    label: tc.value["黑白"],
    value: "0",
    colorList: ["white", "black", "transparent"]
  },
  {
    label: tc.value["黑白红"],
    value: "1",
    colorList: ["white", "black", "red", "transparent"]
  },
  {
    label: tc.value["黑白黄"],
    value: "2",
    colorList: ["white", "black", "yellow", "transparent"]
  },
  {
    label: tc.value["黑白红黄"],
    value: "3",
    colorList: ["white", "black", "red", "yellow", "transparent"]
  }
];

/* 字体列表 */
export const fontFamilyList = ref([
  {
    title: "Microsoft Yahei",
    value: "Microsoft Yahei"
  },
  {
    title: "zfull",
    value: "zfull"
  }
]);

/**
 * 注释: 背景颜色列表
 *
 * */
export const decorationList = ref([
  // {
  //     title: "虚线",
  //     value: "underline dotted",
  // },
  {
    title: t.value["删除线"],
    value: "line-through"
  },
  {
    title: t.value["下划线"],
    value: "underline"
  },
  // {
  //     title: "波浪线",
  //     value: "underline wavy",
  // },
  {
    title: t.value["默认"],
    value: "none"
  }
]);
/**
 * 注释:字体样式
 *
 * */
export const fontStyleList = ref([
  {
    title: t.value["倾斜"],
    value: "italic"
  },
  {
    title: t.value["普通"],
    value: "normal"
  }
]);

/**
 * 注释: 九宫格位置
 *
 * */

export const positionMap = ref([
  {
    title: "左上",
    value: "flex-q"
  },
  {
    title: "上中",
    value: "flex-w"
  },
  {
    title: "右上",
    value: "flex-e"
  },
  {
    title: "中左",
    value: "flex-a"
  },
  {
    title: "中",
    value: "flex-s"
  },
  {
    title: "中右",
    value: "flex-d"
  },
  {
    title: "下左",
    value: "flex-z"
  },
  {
    title: "下中",
    value: "flex-x"
  },
  {
    title: "下右",
    value: "flex-c"
  }
]);

export const verticalAlignList = ref([
  {
    title: "基线",
    value: "baseline"
  },
  {
    title: "底线",
    value: "bottom"
  },
  {
    title: "居中",
    value: "middle"
  },
  {
    title: "文本顶部",
    value: "sub"
  },
  {
    title: "文本底部",
    value: "text-bottom"
  },
  {
    title: "顶部",
    value: "top"
  }
]);

export const whiteSpaceList = ref([
  {
    title: t.value["普通"],
    value: "normal"
  },
  {
    title: t.value["不换行"],
    value: "nowrap"
  },
  {
    title: t.value["原始格式"],
    value: "pre"
  }
]);
export const scopeOptions = [
  {
    label: tc.value["本门店"],
    value: "-"
  },
  {
    label: tc.value["本门店及共享"],
    value: "0"
  },
  {
    label: tc.value["直属子门店"],
    value: "1"
  },
  {
    label: tc.value["本门店及直属下级门店"],
    value: "2"
  },
  {
    label: tc.value["本门店及所有下级门店"],
    value: "3"
  },
  {
    label: tc.value["上级共享"],
    value: "4"
  },
  {
    label: tc.value["超级管理员共享"],
    value: "5"
  }
];
/* 是否 */
export const isList = ref([
  {
    label: tc.value["是"],
    value: "1"
  },
  {
    label: tc.value["否"],
    value: "0"
  }
]);
export const aliasOptions: any = {
  a: "分屏A",
  b: "分屏B"
};
export type ITime = {
  time: "day" | "hour" | "min";
  value: number;
};
export type ITimeList = {
  label: string;
  value: ITime;
};
export const reissueTimeList = ref<ITimeList[]>([
  {
    label: "1小时内",
    value: {
      time: "hour",
      value: 1
    }
  },
  {
    label: "3小时内",
    value: {
      time: "hour",
      value: 3
    }
  },
  {
    label: "1天内",
    value: {
      time: "day",
      value: 1
    }
  },
  {
    label: "7天内",
    value: {
      time: "day",
      value: 7
    }
  }
]);
