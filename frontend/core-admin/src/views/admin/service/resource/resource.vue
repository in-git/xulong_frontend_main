<template>
  <div class="relative">
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item> <IconHome /></a-breadcrumb-item>
      <a-breadcrumb-item>商品素材</a-breadcrumb-item>
    </a-breadcrumb>

    <ResourceTable />
    <FormVue />
  </div>
</template>

<script setup lang="ts">
import FormVue from "./form/Form.vue";

import ResourceTable from "./table/ResourceTable.vue";
</script>

<style lang="scss" scoped></style>
