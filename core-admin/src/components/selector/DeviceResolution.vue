<template>
  <div>
    <a-select @change="emit('change')" allowClear v-model="model" :options="deviceSizeOption">
    </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchDeviceSizeOption, deviceSizeOption } from "@/api/selector/selector";
const emit = defineEmits(["change"]);
const model = defineModel();

onMounted(() => {
  fetchDeviceSizeOption();
});
</script>

<style lang="scss" scoped></style>
