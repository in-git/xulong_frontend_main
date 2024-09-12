<template>
  <div>
    <a-radio-group
      v-bind="$attrs"
      v-model:value="modelValue"
      :disabled="disabled"
      :options="isOptions"
    />
  </div>
</template>

<script setup lang="ts">
import { isOptions } from '@/data/system.options';
const modelValue = defineModel<'1' | '0'>('modelValue');

withDefaults(
  defineProps<{
    disabled?: boolean;
  }>(),
  {
    disabled: false,
  },
);
</script>

<style lang="scss" scoped></style>
