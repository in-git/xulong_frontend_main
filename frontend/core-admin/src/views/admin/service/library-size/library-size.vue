<template>
  <div class="flex flex-col h-100 px-12 py-12 library-size relative">
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item>Home</a-breadcrumb-item>
      <a-breadcrumb-item>Library</a-breadcrumb-item>
    </a-breadcrumb>
    <TableVue></TableVue>
    <a-drawer
      v-model:visible="sizeShowForm"
      popup-container=".library-size"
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
