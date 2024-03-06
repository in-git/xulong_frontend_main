<template>
  <a-tooltip :title="tips" :placement="placement">
    <div class="relative">
      <div class="component-icon" @click="emit('onClick')">
        <slot></slot>
      </div>
      <slot name="dropdown"></slot>
    </div>
  </a-tooltip>
</template>

<script setup lang="ts">
import { type TooltipPlacement } from 'ant-design-vue/es/tooltip';
const emit = defineEmits(['onClick']);

withDefaults(
  defineProps<{
    color?: string;
    tips?: string;
    placement?: TooltipPlacement;
    background?: string;
  }>(),
  {
    background: '#e2e2e2c9',
  },
);
</script>

<style lang="scss" scoped>
.component-icon {
  padding: 0 8px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  color: v-bind(color);
  &:hover {
    background: v-bind(background);
  }
}
</style>
