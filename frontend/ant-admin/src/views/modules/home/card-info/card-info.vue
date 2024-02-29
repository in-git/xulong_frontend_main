<template>
  <div>
    <div v-if="!state">
      <a-space class="w-100" direction="vertical">
        <div v-for="item in 2" :key="item" class="flex flex-col gr-8">
          <a-skeleton active />

          <a-skeleton-avatar active />

          <a-skeleton-input active />

          <div class="flex gc-12">
            <a-skeleton-image v-for="item in 3" :key="item" />
          </div>
        </div>
      </a-space>
    </div>

    <div v-else>
      <h1>Info</h1>
      <div class="module mb-24">
        <h2 class="mb-24 text-999">Tags</h2>
        <a-row justify="space-between" :gutter="24">
          <a-col :span="12" v-for="(item, key) in tagData" :key="key">
            <div class="card" :bordered="false">
              <div class="text-center">
                <img :src="item.img" width="48" />
                <div>
                  <h1 class="text-32">{{ (state.tag as any)[item.key] }}</h1>
                  <div>{{ item.title }}</div>
                </div>
              </div>
            </div>
          </a-col>
        </a-row>
      </div>
      <div class="module" :size="32" direction="vertical">
        <h2 class="mb-24 text-999">Logs</h2>
        <a-row :gutter="24">
          <a-col :span="8" v-for="(item, key) in queueData" :key="key">
            <div class="card px-12">
              <a-flex justify="space-between">
                <a-flex :gap="12">
                  <img :src="item.img" width="48" height="48" class="mr-12" />
                  <div>
                    <h1 class="text-24 mb-12">{{ (state.queue as any)[item.key] }}</h1>
                    <div class="text-999">{{ item.title }}</div>
                  </div>
                </a-flex>
                <RightOutlined :style="{ color: item.color }" />
              </a-flex>
            </div>
          </a-col>
        </a-row>
      </div>
      <h1 class="mt-32">设备变动频次</h1>
      <div id="history"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { homeState } from '@/api/modules/home/home';
import type { HomeState } from '@/api/modules/home/types';
import type { RightOutlined } from '@ant-design/icons-vue';
import * as echarts from 'echarts';
import { queueData, queueSeries, tagData } from './data';

const state = ref<HomeState>();
state.value?.queue.updating;

onMounted(async () => {
  const { data } = await homeState();
  state.value = data.data;
  nextTick(() => {
    let Chart = echarts.init(document.getElementById('history'));
    Chart.setOption(queueSeries);
  });
});
</script>

<style lang="scss" scoped>
.module {
  background: white;
  padding: 16px;
}
.card {
  background: #f8f8f8;
  padding: 12px 0;
  cursor: pointer;
  border-radius: var(--radius);
  &:hover {
    background: #e7f0f8;
  }
}
#history {
  min-height: 320px;
  background: white;
  width: 100%;
}
h1 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
}
</style>
