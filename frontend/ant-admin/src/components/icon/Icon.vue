<template>
  <div class="component-icon">
    <slot></slot>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  color?: string;
}>();
</script>

<style lang="scss" scoped>
.component-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  color: v-bind(color);
  &:hover {
    background: #e2e2e2c9;
  }
}
</style>
