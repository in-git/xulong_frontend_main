<template>
  <div class="flex flex-1 h-full w-full justify-center items-center overflow-x-auto">
    <ThemeEditor
      v-if="currentTheme"
      v-model="currentComponent"
      v-model:scale="currentTheme.scale"
      :data="currentTheme.image"
      :width="currentTheme.width!"
      :height="currentTheme.height!"
      :background="currentTheme.background"
      @select="onSelect"
      @click-stage="onStage"
    />
    <div v-else class="empty w-full h-full p-4 flex justify-center items-center">
      <a-empty description="请选择模版" />
    </div>
  </div>
</template>

<script setup lang="ts">
import type { DragBox } from '@/types/theme';
import { currentComponent, currentTheme, distributionTab } from '../data/data';

const onSelect = (item: DragBox) => {
  currentComponent.value = item;
  distributionTab.value = 'product';
};

const onStage = () => {
  distributionTab.value = 'theme';
};
</script>

<style lang="scss" scoped>
.empty {
  background: var(--background-color);
}
</style>
