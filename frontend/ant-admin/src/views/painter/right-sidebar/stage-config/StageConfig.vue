<template>
  <div>
    <a-card title="Select Background">
      <ColorPicker v-model="currentStage.backgroundColor"></ColorPicker>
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
import ColorPicker from '@/views/components/color-picker/ColorPicker.vue';
import { currentStage } from '../../data/components';
import { stageConfig } from '../../data/stage';
</script>

<style lang="scss" scoped></style>
