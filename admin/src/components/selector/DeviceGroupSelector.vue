<template>
  <div class="group">
    <a-radio-group v-model:value="modelValue" :options="options"></a-radio-group>
  </div>
</template>

<script setup lang="ts">
import { fetchLabelOptions } from '@/api/modules/lcd/lcd-device';
import type { LabeledValue } from 'ant-design-vue/es/select';

const modelValue = defineModel('modelValue');
const options = ref<LabeledValue[]>([]);

onMounted(async () => {
  if (options.value.length === 0) {
    const { data } = await fetchLabelOptions(true);
    options.value = data.data;
  }
});
</script>

<style lang="scss" scoped>
.active {
  background: var(--primary);
  color: white;
}
</style>
