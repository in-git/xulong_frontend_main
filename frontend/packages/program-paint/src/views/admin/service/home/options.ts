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
import { deviceData, queueData, tagData } from "./data";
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
export const queueOptions = computed(() => {
  return queueData.value
});
export const tagOptions = computed(() => {
  console.log(tagData.value);

  return tagData.value;
});

export const deviceOptions = computed(() => {
  return deviceData.value;
});
