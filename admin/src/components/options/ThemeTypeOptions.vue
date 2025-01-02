<template>
  <div>
    <template v-if="themeTypeOptions.length > 0">
      <a-radio-group
        v-if="type === 'radio'"
        :options="themeTypeOptions"
        v-model:value="modelValue"
        v-bind="$attrs"
      ></a-radio-group>
      <a-select
        v-else
        v-model:value="modelValue"
        v-bind="$attrs"
        :options="themeTypeOptions"
        allow-clear
      ></a-select>
    </template>

    <div v-else class="text-gray-400">没有数据</div>
  </div>
</template>

<script setup lang="ts">
import { getThemeDictType, themeTypeOptions } from '@/api/modules/utils/dict.data';

const modelValue = defineModel<string>('modelValue');

withDefaults(
  defineProps<{
    type?: 'select' | 'radio';
  }>(),
  {
    type: 'radio',
  },
);
onMounted(() => {
  getThemeDictType();
});
</script>

<style lang="scss" scoped></style>
