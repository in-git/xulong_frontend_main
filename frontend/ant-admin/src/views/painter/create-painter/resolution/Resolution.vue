<template>
  <div class="resolution flex-1">
    <a-card
      title="Resolution list"
      class="p-8"
      :bordered="false"
      :body-style="{ height: '600px', overflowY: 'auto' }"
    >
      <a-row :gutter="8">
        <a-col
          v-for="(item, key) in resolutionList"
          :key="key"
          :span="6"
          class="mb-8"
          :title="item.description"
          @click="selectResolution(item)"
        >
          <a-card
            :loading="loading"
            :class="{ active: stageConfig.resolutionId === item.resolutionId }"
          >
            <a-descriptions :title="item.description" :column="1">
              <a-descriptions-item label="Width">{{ item.width }}</a-descriptions-item>
              <a-descriptions-item label="Height">{{ item.height }}</a-descriptions-item>
              <a-descriptions-item label="Dpi">{{ item.dpi }}</a-descriptions-item>
              <a-descriptions-item label="Screen scale">{{ item.scale }}</a-descriptions-item>
            </a-descriptions>
          </a-card>
        </a-col>
      </a-row>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import type { Resolution } from '@/api/modules/ink/resolution/types';
import { stageConfig } from '../../data/stage';
import { getResolutionList, loading, resolutionList } from './data';

onMounted(() => {
  getResolutionList();
});

const selectResolution = (item: Resolution) => {
  stageConfig.value.resolutionId = item.resolutionId;
  stageConfig.value.w = item.width;
  stageConfig.value.h = item.height;
  stageConfig.value.scale = item.scale;
  stageConfig.value.resolutionId = item.resolutionId;
};
</script>

<style lang="scss" scoped>
.resolution {
  height: 100%;
}
.active {
  border: 1px solid var(--primary);
}
</style>
