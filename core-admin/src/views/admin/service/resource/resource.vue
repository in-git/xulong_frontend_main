<template>
  <div class="relative">
    <ResourceTable />
    <FormVue />
  </div>
</template>

<script setup lang="ts">
import { resetQuery } from "./data/data";
import FormVue from "./form/Form.vue";

import ResourceTable from "./table/ResourceTable.vue";

onUnmounted(() => {
  resetQuery();
});
</script>

<style lang="scss" scoped></style>
