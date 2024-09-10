<template>
  <div class="canvas-container" @mousedown="startDrag">
    <div class="parent" :style="style">
      <draggable-resizable-vue
        v-for="item in data.image"
        :key="item.id"
        v-model:x="item.x"
        v-model:y="item.y"
        v-model:h="item.h"
        v-model:w="item.w"
        :class="[{ active: item.id === current?.id }]"
        parent=".parent"
        :z="item.z"
        :resizable="false"
        :scale="props.data"
        :draggable="edit"
        @click="selectItem(item)"
      >
        <img :src="item.imageSrc" class="w-100 h-100" />
      </draggable-resizable-vue>
      <!-- 宽高 -->
      <div class="line-w">
        <div>{{ data.width }}px</div>
      </div>
      <div class="line-h">
        <div>{{ data.height }}px</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { LcdTheme } from '@/api/modules/lcd/theme';
import type { DragBox } from '@/types/theme';
import { useEventListener } from '@vueuse/core';
import DraggableResizableVue from 'draggable-resizable-vue3';
import type { CSSProperties } from 'vue';

const stage = ref({
  x: 0,
  y: 0,
});

const current = defineModel<DragBox>('modelValue');
const props = withDefaults(
  defineProps<{
    data: LcdTheme;
    edit: boolean;
    scale: number;
  }>(),
  {
    scale: 1,
  },
);
const startDrag = (de: MouseEvent) => {
  let startX = de.x;
  let startY = de.y;
  const target = de.target as HTMLElement;
  if (!target.classList.contains('canvas-container')) return;
  const mousemove = (me: MouseEvent) => {
    const offsetX = me.x - startX;
    const offsetY = me.y - startY;

    stage.value.x += offsetX;
    stage.value.y += offsetY;
    startX = me.x;
    startY = me.y;
  };
  const mouseup = () => {
    document.removeEventListener('mousemove', mousemove);
    document.removeEventListener('mouseup', mouseup);
  };
  document.addEventListener('mousemove', mousemove);
  document.addEventListener('mouseup', mouseup);
};
const emit = defineEmits(['update:modelValue', 'update:scale']);

const selectItem = (item: DragBox) => {
  emit('update:modelValue', item);
};

const wheelEvent = useEventListener('wheel', e => {
  const delta = e.deltaY > 0 ? 0.1 : -0.1;
  const scaleDelta = Number(Math.min(Math.max(props.data.scale + delta, 0.2), 2).toFixed(1));
  emit('update:scale', scaleDelta);
});

const style = computed((): CSSProperties => {
  const background = props.data.background ? `url(${props.data.background})` : 'white';

  return {
    width: `${props.data.width}px`,
    height: `${props.data.height}px`,
    background,
    transform: `scale(${props.data.scale})`,
    border: '1px solid #ddd',
    left: `${stage.value.x}px`,
    top: `${stage.value.y}px`,
  };
});

onUnmounted(() => {
  wheelEvent();
});
</script>

<style lang="scss" scoped>
.parent {
  height: 100%;
  width: 100%;
  position: relative;
  background-color: white;
  background-repeat: no-repeat !important;
}

.canvas-container {
  width: 100%;
  height: 100% !important;
  border: 1px solid #ddd;
  background-color: #f8f8f8;
  display: flex;
  justify-content: center;
  align-items: center;
  background-size: cover;
  background-position: center;

  overflow: hidden;
  .active {
    border: 1px solid var(--primary) !important;
  }
}
.drv {
  border: 1px solid #000;
}
.line-h {
  position: absolute;
  height: 100%;
  right: -24px;
  top: 0;
  z-index: 10;
  writing-mode: vertical-rl;
  text-orientation: upright;
  text-align: center;
}
.line-w {
  position: absolute;
  width: 100%;
  left: 0;
  top: calc(100%);
  z-index: 10;
  text-align: center;
}
</style>
