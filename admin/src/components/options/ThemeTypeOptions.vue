<template>
  <div>
    <a-radio-group
      v-if="themeTypeOptions.length > 0"
      :options="themeTypeOptions"
      v-model:value="modelValue"
      v-bind="$attrs"
    ></a-radio-group>
    <div v-else class="text-gray-400">没有数据</div>
  </div>
</template>

<script setup lang="ts">
import { themeTypeOptions } from '@/api/modules/utils/data';
import { getThemeDictType } from '@/api/modules/utils/dict.data';

const modelValue = defineModel('modelValue');
onMounted(() => {
  getThemeDictType();
});
</script>

<style lang="scss" scoped></style>
