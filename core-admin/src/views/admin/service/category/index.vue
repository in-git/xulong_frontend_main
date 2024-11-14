<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-drawer
      v-model:visible="showForm"
      popup-container=".draw"
      width="500px"
      :footer="false"
      :mask-closable="false"
    >
      <FormVue></FormVue>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { resetQuery } from "./data/curd";
import { showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";

onUnmounted(() => {
  resetQuery();
});
</script>

<style lang="scss" scoped></style>
