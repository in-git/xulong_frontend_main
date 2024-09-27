<template>
  <div>
    <a-radio-group
      v-if="eslResolutionOptions.length > 0"
      :options="eslResolutionOptions"
      v-model:value="modelValue"
      v-bind="$attrs"
      :disabled="disabled"
    ></a-radio-group>
    <div v-else class="text-gray-400">没有数据</div>
  </div>
</template>

<script setup lang="ts">
import { eslResolutionOptions, getEslResolutionOptions } from '@/api/modules/utils/data';

const modelValue = defineModel('modelValue');

defineProps<{
  disabled?: boolean;
}>();

onMounted(() => {
  getEslResolutionOptions();
});
</script>

<style lang="scss" scoped></style>
