<template>
  <div class="theme-canvas flex items-center justify-center z-10" v-if="visible">
    <a-card
      class="wrapper w-[90%] h-[95%]"
      :body-style="{ padding: '1rem', paddingTop: '0', height: '100%' }"
    >
      <ThemeHead @close="visible = !visible" />
      <div class="main flex gap-2">
        <ThemeSidebar />
        <CoreCanvas :data="data" />
        <ThemeConfig />
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import type { LcdTheme } from '@/api/modules/lcd/theme';
import ThemeSidebar from './sidebar/ThemeSidebar.vue';
import CoreCanvas from './canvas/CoreCanvas.vue';
import ThemeConfig from './config/ThemeConfig.vue';
import ThemeHead from './head/ThemeHead.vue';

const visible = defineModel('visible');

defineProps<{
  data: LcdTheme;
}>();
</script>

<style lang="scss" scoped>
.theme-canvas {
  position: fixed;
  width: 100vw;
  height: 100vh;
  background: var(--background-color);
  top: 0;
  left: 0;
}
.main {
  height: calc(100% - 42px);
}
</style>
