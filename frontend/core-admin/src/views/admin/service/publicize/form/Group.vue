<template>
  <div class="group">
    <a-select placeholder="请选择分组" :options="options"></a-select>
  </div>
</template>

<script setup lang="ts">
import { labelOptions } from "@/api/service/lcd-device/lcd-device";
import { onMounted, ref } from "vue";

const options = ref();
onMounted(async () => {
  const data = await labelOptions();
  options.value = data.data;
});
</script>

<style lang="scss" scoped></style>
