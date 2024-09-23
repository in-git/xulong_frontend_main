<template>
  <div>
    <a-radio-group
      v-if="materialFileTypeOptions.length > 0"
      :options="translateOptions(materialFileTypeOptions)"
      v-model:value="modelValue"
      v-bind="$attrs"
    ></a-radio-group>
    <div v-else class="text-gray-400">没有数据</div>
  </div>
</template>

<script setup lang="ts">
import { getMaterialFileTypeOptions, materialFileTypeOptions } from '@/api/modules/utils/dict.data';
import { translateOptions } from '@/utils/common/common';

const modelValue = defineModel('modelValue');

onMounted(() => {
  getMaterialFileTypeOptions();
});
</script>

<style lang="scss" scoped></style>
