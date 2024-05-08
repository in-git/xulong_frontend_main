<template>
  <ul class="color-picker">
    <li
      v-for="item in backgroundOptions"
      @click="selectColor(item)"
      :key="item"
      :style="{ background: `${item}` }"
      :class="[{ active: item === color }, item]"
      class="flex flex-s"
      style="color: var(--primary)"
    >
      <CheckOutlined class="text-16" v-if="item === color" />
    </li>
  </ul>
</template>

<script setup lang="ts">
import { COLOR } from '@/views/painter/types/enum';

const color = ref<COLOR>();
const backgroundOptions: COLOR[] = [COLOR.WHITE, COLOR.RED, COLOR.BLACK, COLOR.TRANSPARENT];

const emit = defineEmits(['update:modelValue', 'change']);
const props = defineProps<{
  modelValue?: COLOR;
}>();

const selectColor = (item: COLOR) => {
  color.value = item;
  emit('update:modelValue', color.value);
  emit('change', color.value);
};

watch(
  props,
  () => {
    color.value = props.modelValue;
  },
  {
    deep: true,
    immediate: true,
  },
);
</script>

<style lang="scss" scoped>
.color-picker {
  display: flex;
  gap: 8px;
  $wh: 24px;
  li {
    width: $wh;
    height: $wh;
    border-radius: var(--radius);
    border: 1px solid #ddd;
    cursor: pointer;
  }
  li.active {
    border: 1px solid var(--primary);
  }
  .transparent {
    background-image: linear-gradient(90deg, #ccc 1px, transparent 1px),
      linear-gradient(#ccc 1px, transparent 1px) !important;
    background-size: 9px 9px !important;
    background-position: -3px -3px !important;
  }
  .red {
    background-color: #fa4040 !important;
    color: white !important;
  }
}
</style>
