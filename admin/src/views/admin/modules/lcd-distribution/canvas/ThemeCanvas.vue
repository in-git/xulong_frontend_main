<template>
  <div class="flex flex-1 h-full">
    <ThemeEditor
      v-if="currentTheme"
      v-model="currentComponent"
      v-model:scale="currentTheme.scale"
      :data="currentTheme.image"
      :width="currentTheme.width!"
      :height="currentTheme.height!"
      :background="currentTheme.background"
    />
    <div v-else class="empty w-full h-full p-4 flex justify-center items-center">
      <a-empty description="请选择模版" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { currentComponent, currentTheme } from '../data/data';
</script>

<style lang="scss" scoped>
.empty {
  background: var(--background-color);
}
</style>
