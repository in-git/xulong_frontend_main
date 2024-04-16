<template>
  <div class="pt-4">
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item> <IconHome /></a-breadcrumb-item>
      <a-breadcrumb-item>素材审核</a-breadcrumb-item>
    </a-breadcrumb>

    <TableVue />
  </div>
</template>

<script setup lang="ts">
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
