<template>
  <div class="flex flex-col h-100 gr-16">
    <a-row :gutter="16" class="flex-1">
      <a-col :span="16">
        <a-row>
          <a-col :span="12">
            <a-card :title="t['标签状态']">
              <div id="tag"></div>
            </a-card>
          </a-col>
          <a-col :span="12">
            <a-card :title="t['基站状态']">
              <div id="station"></div>
            </a-card>
          </a-col>
        </a-row>
      </a-col>
      <a-col :span="8">
        <a-card :title="t['下发队列']">
          <div id="queue"></div>
        </a-card>
      </a-col>
    </a-row>
    <a-row :gutter="16" class="flex-2 h-100">
      <a-col :span="16">
        <a-card :title="t['设备变动频次']">
          <div id="device"></div>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card> 标签状态 </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import * as echarts from "echarts/core";
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
} from "echarts/components";
import { GridComponent } from "echarts/components";
import { UniversalTransition } from "echarts/features";
import { LineChart, PieChart } from "echarts/charts";
import { LabelLayout } from "echarts/features";
import { CanvasRenderer } from "echarts/renderers";
import { onMounted } from "vue";
import {
  deviceOptions,
  queuOptions,
  stationOptions,
  tagOptions,
} from "./options";
import { watch } from "vue";
import translate from "@/hook/useTranslate";

const t = translate("系统主页");
echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  PieChart,
  CanvasRenderer,
  LabelLayout,
  LineChart,
  UniversalTransition,
  GridComponent,
]);
const echartsList = [
  {
    id: "station",
    options: stationOptions,
  },
  {
    id: "tag",
    options: tagOptions,
  },
  {
    id: "queue",
    options: queuOptions,
  },
  {
    id: "device",
    options: deviceOptions,
  },
];
onMounted(() => {
  echartsList.forEach((item) => {
    const dom = document.getElementById(item.id)!;
    const charts = echarts.init(dom);
    charts.setOption(item.options.value, true);
  });
});

watch(
  translate,
  () => {
    echartsList.forEach((item) => {
      const dom = document.getElementById(item.id)!;
      const charts = echarts.getInstanceByDom(dom)!;
      charts.setOption(item.options.value, true);
    });
  },
  {
    deep: true,
  }
);
</script>

<style lang="scss" scoped>
#queue,
#station,
#tag {
  height: 100%;
  min-height: 300px;
}
#device {
  min-height: 400px;
  height: 100%;
}
</style>
