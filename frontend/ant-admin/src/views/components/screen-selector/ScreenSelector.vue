<template>
  <div class="split-screen">
    <div
      v-for="item in screenTypes"
      :key="item.type"
      class="grid-container"
      :class="[item.type, { active: current.includes(item) }]"
    >
      <div class="grid-item" @click="selectScreen(item)" v-for="v in item.count" :key="v"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { createScreen, screenTypes, type ScreenType } from './data';

const props = withDefaults(
  defineProps<{
    mode?: 'multiple' | 'single';
    screen?: ScreenType;
  }>(),
  {
    mode: 'single',
  },
);
const emit = defineEmits(['select', 'update:screen']);
const current = ref<ScreenType[]>([]);

const selectScreen = (item: ScreenType) => {
  if (props.mode === 'multiple') {
    current.value.push(item);
    emit('select', current.value);
    emit('update:screen', current.value);
  } else {
    current.value = [item];
    emit('select', item);
  }
};

watch(
  props,
  () => {
    if (props.screen) {
      current.value = [props.screen];
      createScreen(props.screen);
    }
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
.split-screen {
  display: flex;
  gap: 8px;
}
.grid-container {
  display: grid;
  width: 100px;
  height: 60px;
  border: 1px solid #aaa;
  border-radius: var(--radius);
  overflow: hidden;
  .grid-item {
    background-color: #f5f2f3;
    cursor: pointer;
  }
  .grid-item:nth-child(1) {
    background: #f5f2f3;
  }
  .grid-item:nth-child(2) {
    background: #c9e1fc;
  }
  .grid-item:nth-child(3) {
    background: #89a3c0;
  }
}
.active {
  border: 1px solid var(--primary);
}
.vertical {
  // grid-template-columns: 0.5fr 0.5fr;
}
.horizontal {
  grid-template-columns: 1fr 1fr;
}
</style>
