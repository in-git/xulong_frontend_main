<template>
  <div class="flex flex-col h-100 px-12 py-12">
    <a-breadcrumb class="mb-12">
      <a-breadcrumb-item>
        <IconApps />
      </a-breadcrumb-item>
      <a-breadcrumb-item>Channel</a-breadcrumb-item>
      <a-breadcrumb-item>News</a-breadcrumb-item>
    </a-breadcrumb>
    <TableVue></TableVue>
  </div>
</template>

<script setup lang="ts">
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
