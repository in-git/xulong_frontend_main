<template>
  <div class="template-container">
    <TableVue></TableVue>
    <div v-if="showForm">
      <a-drawer
        v-model:visible="showForm"
        popup-container=".draw"
        title="Edit"
        width="500px"
        :footer="false"
        :mask-closable="false"
      >
        <FormVue></FormVue>
      </a-drawer>
    </div>
  </div>
</template>

<script setup lang="ts">
import { showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
