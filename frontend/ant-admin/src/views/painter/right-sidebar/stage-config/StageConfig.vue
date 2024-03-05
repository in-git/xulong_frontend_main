<template>
  <div>
    <a-card title="Select Background">
      <ul class="background-selector">
        <li
          v-for="item in backgroundOptions"
          @click="currentComponent.backgroundColor = item"
          :key="item"
          :style="{ background: `${item}` }"
          :class="{ active: item === currentComponent.backgroundColor }"
          class="flex flex-s"
        >
          <CheckOutlined
            class="text-16"
            v-if="item === currentComponent.backgroundColor"
            style="color: var(--primary)"
          />
        </li>
      </ul>
    </a-card>

    <a-card class="mt-8">
      <a-descriptions title="Stage Config" :column="1">
        <a-descriptions-item label="Width">{{ stageConfig.w }}px</a-descriptions-item>
        <a-descriptions-item label="Height">{{ stageConfig.h }}px</a-descriptions-item>
        <a-descriptions-item label="Stage scale">
          {{ stageConfig.scale * 100 }}%
        </a-descriptions-item>
        <a-descriptions-item label="Device color">
          {{ getLabel(stageConfig.deviceColor, deviceColorOptions) }}
        </a-descriptions-item>
      </a-descriptions>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { deviceColorOptions } from '@/data/options/management';
import { getLabel } from '@/data/options/utils';
import { currentComponent } from '../../data/components';
import { stageConfig } from '../../data/stage';
import { COLOR } from '../../types/enum';

const backgroundOptions: COLOR[] = [COLOR.WHITE, COLOR.RED, COLOR.BLACK];
</script>

<style lang="scss" scoped>
.background-selector {
  display: flex;
  gap: 8px;
  li {
    width: 32px;
    height: 32px;
    border-radius: var(--radius);
    border: 1px solid #ddd;
    cursor: pointer;
  }
  li.active {
    border: 1px solid var(--primary);
  }
}
</style>
