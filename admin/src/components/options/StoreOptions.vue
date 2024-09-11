<template>
  <div>
    <a-radio-group
      v-bind="$attrs"
      v-model:value="modelValue"
      :options="storeOptions"
    ></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { getStoreOptions, storeOptions } from '@/api/modules/utils/data';

const modelValue = defineModel('modelValue');
onMounted(() => {
  getStoreOptions();
});
</script>

<style lang="scss" scoped></style>
