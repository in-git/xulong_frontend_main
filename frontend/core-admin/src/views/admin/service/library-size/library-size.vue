<template>
  <div class="flex flex-col h-100 library-size relative p-12">
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item>
        <IconHome />
      </a-breadcrumb-item>
      <a-breadcrumb-item>素材列表</a-breadcrumb-item>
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
