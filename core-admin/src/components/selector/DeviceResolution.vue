<template>
  <div>
    <a-select allowClear v-model="model" :options="deviceSizeOption"> </a-select>
  </div>
</template>

<script setup lang="ts">
import { fetchDeviceSizeOption, deviceSizeOption } from "@/api/selector/selector";

const model = defineModel<string>();
if (deviceSizeOption.value.length === 0) {
  fetchDeviceSizeOption();
}
</script>

<style lang="scss" scoped></style>
