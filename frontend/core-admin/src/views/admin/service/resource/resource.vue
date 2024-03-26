<template>
  <div class="relative">
    <ResourceHead />
    <ResourceTable />
    <FormVue />
  </div>
</template>

<script setup lang="ts">
import FormVue from "./form/Form.vue";
import ResourceHead from "./head/ResourceHead.vue";
import ResourceTable from "./table/ResourceTable.vue";
</script>

<style lang="scss" scoped></style>
