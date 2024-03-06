<template>
  <div class="text-grid">
    <div
      v-for="(item, key) in map"
      :key="key"
      class="grid-item"
      :class="{ active: currentData === item.value }"
      @click="select(item)"
    ></div>
  </div>
</template>

<script setup lang="ts">
import type { TextPosition } from '@/views/painter/types/types';

const props = defineProps<{
  modelValue: TextPosition;
}>();
const emit = defineEmits(['update:modelValue', 'change']);
const currentData = ref<TextPosition>('flex-a');
interface IData {
  title: string;
  value: TextPosition;
}
const map: IData[] = [
  {
    title: 'Top right',
    value: 'flex-q',
  },
  {
    title: 'Top center',
    value: 'flex-w',
  },
  {
    title: 'Right top',
    value: 'flex-e',
  },
  {
    title: 'Center left',
    value: 'flex-a',
  },
  {
    title: 'Center',
    value: 'flex-s',
  },
  {
    title: 'Center right',
    value: 'flex-d',
  },
  {
    title: 'Bottom left',
    value: 'flex-z',
  },
  {
    title: 'Bottom center',
    value: 'flex-x',
  },
  {
    title: 'Bottom right',
    value: 'flex-c',
  },
];
const select = (item: IData) => {
  currentData.value = item.value;
  emit('update:modelValue', currentData.value);
  emit('change', currentData.value);
};
watch(
  props,
  () => {
    currentData.value = props.modelValue;
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
.text-grid {
  display: inline-grid;
  gap: 2px;
  grid-template-columns: repeat(3, 24px);
  grid-template-rows: repeat(3, 24px);
  border: 1px solid #ddd;
  padding: 4px;
  border-radius: 2px;
  .grid-item {
    border: 1px solid #eee;
    cursor: pointer;
    border-radius: 2px;
    &:hover {
      background-color: #f5f2f3;
    }
  }
  .active {
    background-color: var(--primary) !important;
  }
}
</style>
