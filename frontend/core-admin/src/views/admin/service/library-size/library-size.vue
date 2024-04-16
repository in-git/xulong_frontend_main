<template>
  <div class="template-container">
    <TableVue></TableVue>
    <a-drawer
      v-model:visible="sizeShowForm"
      popup-container=".template-container"
      title="Edit"
      width="400px"
      :footer="false"
    >
      <FormVue></FormVue>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { sizeShowForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
