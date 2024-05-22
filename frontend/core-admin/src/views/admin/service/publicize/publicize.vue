<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-modal
      v-model:visible="showForm"
      width="800px"
      popup-container=".draw"
      title="Edit"
      :footer="false"
      :mask-closable="false"
    >
      <FormVue></FormVue>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
