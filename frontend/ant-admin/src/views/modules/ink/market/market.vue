<template>
  <div class="market p-12 system-module">
    <a-card class="mb-12">
      <div class="market-title">Market List</div>
    </a-card>
    <div :loading="loading">
      <a-row v-if="loading">
        <a-col :span="2" v-for="item in 40" :key="item" class="mb-12">
          <a-skeleton-image />
        </a-col>
      </a-row>
      <div v-else>
        <Waterfall :list="imageList" :gutter="24">
          <template #item="{ item, url }">
            <div class="card">
              <LazyImg :url="url" />
              <div class="template-title">{{ item.name }}</div>
            </div>
          </template>
        </Waterfall>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { listMarket } from '@/api/modules/ink/market/market';
import { LazyImg, Waterfall } from 'vue-waterfall-plugin-next';
import 'vue-waterfall-plugin-next/dist/style.css';
import type { ViewCard } from 'vue-waterfall-plugin-next/dist/types/types/waterfall';

const imageList = ref<ViewCard[]>([]);
const loading = ref(true);
const getTemplateImages = async () => {
  loading.value = true;
  const { data } = await listMarket();
  //  imageList.value=data
  console.log(data);
  imageList.value = data.rows.map(e => {
    return {
      src: e.imgSrc,
      name: e.templateName,
      id: e.templateId,
    };
  });
  loading.value = false;
};

onMounted(() => {
  getTemplateImages();
});
</script>

<style lang="scss" scoped>
.waterfall-list {
  border: 1px solid #fff;
  .card {
    border-radius: var(--radius);
    cursor: pointer;
    background-color: white;
    padding: 8px;
  }
  .template-title {
    line-height: 18px;
    color: #999;
    border-top: 1px solid #999;
  }
}
.market-title {
  font-size: 18px;
  font-weight: bold;
}
.system-module {
  background-color: #e9e9e9;
}
</style>
