<template>
  <div class="text-grid">
    <template v-for="(item, key) in options" :key="key">
      <a-tooltip :title="item.label" :mouseLeaveDelay="0">
        <div
          class="grid-item"
          :class="{ active: currentData === item.value }"
          @click="select(item)"
        ></div>
      </a-tooltip>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { TextPosition } from '@/views/painter/types/types';

const props = defineProps<{
  modelValue?: TextPosition;
  options: KV[];
}>();
const emit = defineEmits(['update:modelValue', 'change']);
const currentData = ref<string | number>('flex-a');

const select = (item: KV) => {
  currentData.value = item.value;
  emit('update:modelValue', currentData.value);
  emit('change', currentData.value);
};
watch(
  props,
  () => {
    if (props.modelValue) {
      currentData.value = props.modelValue;
    }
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
