<template>
  <div>
    <a-radio-group v-model:value="modalValue" :options="currentOptions"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { isOptions, majorList, scopeOptions, statusOptions } from '@/data/system.options';
import type { LabeledValue } from 'ant-design-vue/es/select';
const currentOptions = ref<LabeledValue[]>([]);
const modalValue = defineModel<string>('modalValue');

const props = defineProps<{
  option: 'is' | 'major' | 'status' | 'scoped';
}>();

const optionsList = [
  {
    key: 'is',
    options: isOptions,
  },
  {
    key: 'major',
    options: majorList,
  },
  {
    key: 'status',
    options: statusOptions,
  },
  {
    key: 'scoped',
    options: scopeOptions,
  },
];

optionsList.forEach(e => {
  if (e.key === props.option) {
    currentOptions.value = e.options;
  }
});
</script>

<style lang="scss" scoped></style>
