<template>
  <div class="relative animate__animated animate__zoomIn">
    <a-tooltip :title="tips" :placement="placement">
      <div class="component-icon" @click="emit('onClick')">
        <slot></slot>
      </div>
    </a-tooltip>
    <slot name="dropdown"></slot>
  </div>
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
    size?: string;
    padding?: string;
  }>(),
  {
    background: '#e2e2e2c9',
    size: '16px',
    padding: '8px',
  },
);
</script>

<style lang="scss" scoped>
.component-icon {
  padding: v-bind(padding);
  display: inline-flex;
  align-items: center;
  line-height: initial;
  justify-content: center;
  border-radius: 4px;
  line-height: v-bind(size);
  cursor: pointer;
  font-size: v-bind(size);
  color: v-bind(color);
  &:hover {
    background: v-bind(background);
  }
}
</style>
