<template>
  <div>
    <a-radio-group
      :options="eslResolutionOptions"
      v-model:value="modelValue"
      v-bind="$attrs"
    ></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { eslResolutionOptions, getEslResolutionOptions } from '@/api/modules/utils/data';

const modelValue = defineModel('modelValue');
onMounted(() => {
  getEslResolutionOptions();
});
</script>

<style lang="scss" scoped></style>
