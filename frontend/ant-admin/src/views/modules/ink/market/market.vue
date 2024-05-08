<template>
  <div class="market p-12 system-module">
    <a-card class="mb-12">
      <div class="market-title">Market List</div>
    </a-card>
    <div class="mark-container">
      <Waterfall :list="imageList" background-color="#f5f2f3" class="h-100" :gutter="8">
        <template #item="{ item, url }">
          <div class="card" @click="current = item.id" :class="{ active: current === item.id }">
            <LazyImg :url="url" style="border-bottom: 1px solid #ddd" />
            <div class="template-title">
              <div>
                <a-tag :bordered="false">{{ item.desc }}</a-tag>
                <a-divider class="ml-4" type="vertical"></a-divider>
                <a-tag :bordered="false">{{ item.width }}*{{ item.height }}</a-tag>
              </div>
              <div class="mt-4">
                {{ item.name }}
              </div>
            </div>
            <div class="copied flex flex-s">
              <a-button type="primary">Use</a-button>
            </div>
          </div>
        </template>
      </Waterfall>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listMarket } from '@/api/modules/ink/market/market';
import { LazyImg, Waterfall } from 'vue-waterfall-plugin-next';
import 'vue-waterfall-plugin-next/dist/style.css';
import type { ViewCard } from 'vue-waterfall-plugin-next/dist/types/types/waterfall';

import { marketQuery } from './data';
const imageList = ref<ViewCard[]>([]);

const loading = ref(true);

const current = ref<string>('');
const getTemplateImages = async () => {
  loading.value = true;
  const { data } = await listMarket(marketQuery.value);
  //  imageList.value=data
  imageList.value = data.rows.map(e => {
    return {
      src: e.imgSrc,
      name: e.templateName,
      id: e.templateId,
      desc: e.resolutionDesc,
      width: e.resolutionWidth,
      height: e.resolutionHeight,
    };
  });
  loading.value = false;
};

onMounted(() => {
  getTemplateImages();
});
</script>

<style lang="scss" scoped>
@import './style';
</style>
