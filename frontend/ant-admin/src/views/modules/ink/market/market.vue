<template>
  <div class="market p-12">
    <h3 class="text-bold text-24 mb-12">Template List</h3>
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
              <p class="text">{{ item.name }}</p>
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
  background: transparent;
  .card {
    border-radius: var(--radius);
    cursor: pointer;
  }
}
</style>
