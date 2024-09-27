<template>
  <div>
    <a-radio-group disabled :options="deviceColorList" v-model:value="modelValue"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { deviceColorList } from '@/data/system.options';
const modelValue = defineModel('modelValue');
defineProps<{
  disabled?: boolean;
}>();
</script>

<style lang="scss" scoped></style>
