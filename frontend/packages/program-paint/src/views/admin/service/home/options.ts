import translate from "@/hook/useTranslate";
import {
  TitleComponentOption,
  TooltipComponentOption,
  LegendComponentOption,
  PieSeriesOption,
  LineSeriesOption,
} from "echarts";
import * as echarts from "echarts/core";
import { computed } from "vue";
type EChartsOption = echarts.ComposeOption<
  | TitleComponentOption
  | TooltipComponentOption
  | LegendComponentOption
  | PieSeriesOption
  | LineSeriesOption
>;
const t = translate("系统主页");

export const stationOptions = computed<EChartsOption>(() => {
  return {
    title: {
      text: t.value["基站状态"],
      left: "center",
    },
    tooltip: {
      trigger: "item",
    },
    series: [
      {
        type: "pie",
        radius: "50%",
        data: [
          { value: 1048, name: t.value["在线"] },
          { value: 735, name: t.value["离线"] },
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: "rgba(0, 0, 0, 0.5)",
          },
        },
      },
    ],
  };
});
export const queuOptions = computed<EChartsOption>(() => {
  return {
    title: {
      text: t.value["下发队列"],
      left: "center",
    },
    tooltip: {
      trigger: "item",
    },
    series: [
      {
        name: "Access From",
        type: "pie",
        radius: "50%",
        data: [
          { value: 1048, name: t.value["更新中"] },
          { value: 735, name: t.value["已完成"] },
          { value: 580, name: t.value["已过期"] },
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: "rgba(0, 0, 0, 0.5)",
          },
        },
      },
    ],
  };
});
export const tagOptions = computed<EChartsOption>(() => {
  return {
    title: {
      text: t.value["标签状态"],
      left: "center",
    },
    tooltip: {
      trigger: "item",
    },
    series: [
      {
        name: "Access From",
        type: "pie",
        radius: "50%",
        data: [
          { value: 1048, name: t.value["在线"] },
          { value: 735, name:t.value["离线"] },
        ],
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: "rgba(0, 0, 0, 0.5)",
          },
        },
      },
    ],
  };
});

export const deviceOptions = computed<EChartsOption>(() => {
  return {
    xAxis: {
      type: "category",
      data: ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
    },
    yAxis: {
      type: "value",
    },
    series: [
      {
        data: [150, 230, 224, 218, 135, 147, 260],
        type: "line",
      },
    ],
  };
});
