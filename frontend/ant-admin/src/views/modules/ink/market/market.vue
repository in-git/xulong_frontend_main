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
        <Waterfall :list="imageList" :gutter="24" style="min-height: 700px">
          <template #item="{ item, url }">
            <div class="card" @click="current = item.id" :class="{ active: current === item.id }">
              <LazyImg :url="url" style="border-bottom: 1px solid #ddd" />
              <div class="template-title">{{ item.name }}</div>
              <div class="copied flex flex-s">
                <a-button type="primary">Use</a-button>
              </div>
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

const current = ref<string>('');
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
    border: 2px solid #e4e4e4;
    overflow: hidden;

    .copied {
      background: #00000079;
      position: absolute;
      left: 0;
      top: 0;
      width: 100%;
      height: calc(100%);
      opacity: 0;
      transition: opacity 0.1s;
      transition-delay: 0.1s;
    }
    &:hover {
      .copied {
        transform: translateY(0);
        opacity: 1;
      }
    }
  }
  .template-title {
    line-height: 18px;
    color: #252623;
    padding: 8px;
    font-weight: bold;
    border-bottom: 1px solid #eee;
  }
}
.market-title {
  font-size: 18px;
  font-weight: bold;
}
.system-module {
  background-color: #f5f2f3;
}
.active {
  border: 2px solid var(--primary) !important;
}
</style>
