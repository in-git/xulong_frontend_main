<template>
  <div class="flex flex-col h-100">
    <a-row :gutter="16" class="flex-1">
      <a-col :span="16">
        <a-row>
          <a-col :span="12">
            <a-card title="标签状态">
              <div id="tag"></div>
            </a-card>
          </a-col>
          <a-col :span="12">
            <a-card title="基站状态">
              <div id="station"></div>
            </a-card>
          </a-col>
        </a-row>
      </a-col>
      <a-col :span="8">
        <a-card> 标签状态 </a-card>
      </a-col>
    </a-row>
    <a-row :gutter="16" class="flex-2 h-100">
      <a-col :span="16">
        <a-card> 标签状态 </a-card>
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
import { PieChart, PieSeriesOption } from "echarts/charts";
import { LabelLayout } from "echarts/features";
import { CanvasRenderer } from "echarts/renderers";
import { onMounted } from "vue";
import { stationOptions } from "./station";

echarts.use([
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  PieChart,
  CanvasRenderer,
  LabelLayout,
]);

onMounted(() => {
  const stationDom = document.getElementById("station")!;
  const tagDom = document.getElementById("tag")!;
  const stationChart = echarts.init(stationDom);
  const tagChart = echarts.init(tagDom);
  stationChart.setOption(stationOptions);
  tagChart.setOption(stationOptions);
});
</script>

<style lang="scss" scoped>
#station,
#tag {
  height: 300px;
  width: 300px;
}
</style>
