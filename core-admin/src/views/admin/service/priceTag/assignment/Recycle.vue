<template>
  <div class="flex justify-center">
    <a-button type="primary" @click="recycle">一键回收</a-button>
  </div>
</template>

<script setup lang="ts">
import { mediaRecover } from "@/api/service/lcd-device/lcd-device";
import { resp } from "@/utils/form";
import { selectedKeys } from "../data/form";

const recycle = () => {
  resp(mediaRecover, selectedKeys.value);
};
</script>

<style lang="scss" scoped></style>
