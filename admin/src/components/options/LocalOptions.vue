<template>
  <div>
    <a-radio-group v-model:value="modelValue" :options="currentOptions"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { optionsList } from '@/data/system.options';
import type { SYSTEM_OPTION_TYPE } from '@/enum/system';
import { translateOptions } from '@/utils/common/common';
import type { LabeledValue } from 'ant-design-vue/es/select';
const currentOptions = ref<LabeledValue[]>([]);
const modelValue = defineModel<string>('modelValue');

const props = defineProps<{
  option: SYSTEM_OPTION_TYPE;
}>();

optionsList.forEach(e => {
  if (e.key === props.option) {
    currentOptions.value = translateOptions(e.options);
  }
});
</script>

<style lang="scss" scoped></style>
