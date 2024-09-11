<template>
  <div>
    <a-radio-group
      v-if="storeOptions.length > 0"
      v-bind="$attrs"
      v-model:value="modelValue"
      :options="storeOptions"
    ></a-radio-group>
    <div v-else class="text-gray-400">没有数据</div>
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
