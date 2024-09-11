<template>
  <div>
    <a-radio-group v-bind="$attrs" v-model:value="modelValue" disabled :options="isOptions" />
  </div>
</template>

<script setup lang="ts">
import { isOptions } from '@/data/system.options';
const modelValue = defineModel<'1' | '0'>('modelValue');

defineProps<{
  disabled?: boolean;
}>();
</script>

<style lang="scss" scoped></style>
