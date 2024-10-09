<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-drawer
      v-model:visible="showForm"
      popup-container=".drawer"
      width="500px"
      :footer="false"
      :mask-closable="false"
    >
      <FormVue></FormVue>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { onUnmounted } from "vue";
import { showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";

onUnmounted(() => {});
</script>

<style lang="scss" scoped></style>
