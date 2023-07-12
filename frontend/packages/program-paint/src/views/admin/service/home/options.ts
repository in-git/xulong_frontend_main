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
import { deviceData, queueData, stationData, tagData } from "./data";
type EChartsOption = echarts.ComposeOption<
  | TitleComponentOption
  | TooltipComponentOption
  | LegendComponentOption
  | PieSeriesOption
  | LineSeriesOption
>;
const t = translate("系统主页");

export const stationOptions = computed(() => {
  return stationData.value;
});
export const queueOptions = computed(() => {
  return queueData.value;
});
export const tagOptions = computed(() => {
  return tagData.value;
});

export const deviceOptions = computed(() => {
  return deviceData.value;
});
