<template>
  <div>
    <a-radio-group
      v-if="listLibrarySizeOptions.length > 0"
      :options="listLibrarySizeOptions"
      v-model:value="modelValue"
      v-bind="$attrs"
      :disabled="disabled"
    ></a-radio-group>
    <div v-else class="text-gray-400">没有数据</div>
  </div>
</template>

<script setup lang="ts">
import { listLibrarySizeOptions, getLibrarySizeOptions } from '@/api/modules/utils/data';

const modelValue = defineModel('modelValue');
defineProps<{
  disabled?: boolean;
}>();
onMounted(() => {
  getLibrarySizeOptions();
});
</script>

<style lang="scss" scoped></style>
