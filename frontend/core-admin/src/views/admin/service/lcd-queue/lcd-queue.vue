<template>
  <div class="lcd-queue">
    <a-card class="mb-8"> 下发记录 </a-card>
    <a-table></a-table>
  </div>
</template>

<script setup lang="ts">
import { mediaQueue } from "@/api/service/lcd-queue/lcdQueue";
import { onMounted } from "vue";

onMounted(async () => {
  const data = await mediaQueue();
  console.log(data);
});
</script>

<style lang="scss" scoped></style>
