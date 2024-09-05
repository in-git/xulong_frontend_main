<template>
  <div class="flex gap-4 flex-col">
    <div class="grid lg:grid-cols-2 gap-4 flex-wrap">
      <a-card title="快捷导航" class="flex-1">
        <div class="grid grid-cols-3 gap-8">
          <a-card>批量下发</a-card>
          <a-card>批量下发</a-card>
          <a-card>批量下发</a-card>
        </div>
      </a-card>

      <a-card class="flex-1 status" :loading="loading" title="状态">
        <div class="grid grid-cols-3 gap-4" v-if="state">
          <a-card :body-style="{ padding: 0 }">
            <h1 class="text-[1.5rem]">标签状态</h1>
            <div class="tag-items">
              <div>
                <span class="text-[1.2rem]">在线设备</span>
                <a-tag :bordered="false" color="green">
                  {{ state.tag.online }}
                </a-tag>
              </div>

              <div class="text-[1.2rem]">
                离线设备
                <a-tag :bordered="false" color="red">{{ state.tag.offline }}</a-tag>
              </div>
            </div>
          </a-card>
          <a-card :body-style="{ padding: 0 }">
            <h1 class="text-[1.5rem]">基站状态</h1>
            <div class="tag-items">
              <div class="text-[1.2rem]">
                <span>在线设备</span>
                <a-tag :bordered="false" color="green">{{ state.station.online }}</a-tag>
              </div>

              <div class="text-[1.2rem]">
                <span>离线设备</span>
                <a-tag :bordered="false" color="red">{{ state.station.offline }}</a-tag>
              </div>
            </div>
          </a-card>

          <a-card :body-style="{ padding: 0 }">
            <h1 class="text-[1.5rem]">下发日志</h1>
            <div class="tag-items">
              <div class="text-[1.2rem]">
                <span>已完成</span>
                <a-tag :bordered="false" color="green">{{ state.queue.updated }}</a-tag>
              </div>

              <div class="text-[1.2rem]">
                <span>已过期</span>
                <a-tag :bordered="false" color="red">{{ state.queue.timeout }}</a-tag>
              </div>

              <div class="text-[1.2rem]">
                <span>更新中</span>
                <a-tag :bordered="false" color="yellow">{{ state.queue.updating }}</a-tag>
              </div>
            </div>
          </a-card>
        </div>
      </a-card>
    </div>
    <a-card title="设备变动">
      <div id="device"></div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { LineChart, PieChart } from 'echarts/charts';
import {
  GridComponent,
  LegendComponent,
  TitleComponent,
  TooltipComponent,
} from 'echarts/components';
import * as echarts from 'echarts/core';
import { LabelLayout, UniversalTransition } from 'echarts/features';
import { CanvasRenderer } from 'echarts/renderers';
import { onMounted } from 'vue';
import { deviceData } from './data';
import { getHomePageState, type HomeState } from '@/api/modules/esl/home';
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

const loading = ref();
const state = ref<HomeState>();
onMounted(async () => {
  loading.value = true;
  const { data } = await getHomePageState();
  state.value = data.data;
  deviceData.value.xAxis.data = Object.keys(state.value.hz).map((e: any) => e);
  nextTick(() => {
    const dom = document.getElementById('device');
    if (!dom) return;
    dom.querySelector('canvas');
    let charts = echarts.init(dom);
    charts.setOption(deviceData.value, true);
    loading.value = false;
  });
});
</script>

<style lang="scss" scoped>
#device {
  height: 300px;
}

.status {
  .ant-card {
    border: none;
  }

  :deep(.ant-tag) {
    width: 48px;
    height: 48px;
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 14px;
    font-weight: 600;
    margin-top: 8px;
  }

  .tag-items {
    display: flex;
    gap: 12px;
    margin-top: 12px;

    span {
      color: #999;
    }
  }
}
</style>
@/api/modules/esl
