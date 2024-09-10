<template>
  <div class="theme-canvas flex items-center justify-center z-10" v-if="visible">
    <a-card
      class="wrapper xl:w-[90%] xl:h-[95%] sm:w-[98%] sm:h-[98%]"
      :body-style="{ padding: '1rem', paddingTop: '0', height: '100%' }"
    >
      <ThemeHead @close="visible = !visible" />
      <div class="main flex gap-2">
        <ThemeSidebar />
        <ThemeEditor
          class="flex-1"
          v-model="currentComponent"
          v-model:scale="currentTheme.scale"
          :data="currentTheme.image"
          :width="currentTheme.width!"
          :height="currentTheme.height!"
          :background="currentTheme.background"
          edit
        ></ThemeEditor>
        <ThemeConfig @update="update" />
      </div>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import type { LcdTheme } from '@/api/modules/lcd/theme';
import ThemeSidebar from './sidebar/ThemeSidebar.vue';
import ThemeConfig from './config/ThemeConfig.vue';
import ThemeHead from './head/ThemeHead.vue';
import { currentTheme, currentComponent } from './data/data';
const emit = defineEmits(['update']);
const visible = defineModel('visible');
const update = () => {
  visible.value = false;
  emit('update');
};
const props = defineProps<{
  data: LcdTheme;
}>();

currentTheme.value = props.data;

watch(
  props,
  () => {
    currentTheme.value = props.data;
  },
  { deep: true, immediate: true },
);
</script>

<style lang="scss" scoped>
.theme-canvas {
  position: fixed;
  width: 100vw;
  height: 100vh;
  background: var(--opacity-background);
  top: 0;
  left: 0;
}
.main {
  height: calc(100% - 42px);
}
</style>
