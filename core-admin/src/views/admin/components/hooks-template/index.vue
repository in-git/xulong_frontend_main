<template>
  <div>
    <TableVue />
    <FormVue />
  </div>
</template>

<script setup lang="ts">
import FormVue from "./FormVue.vue";
import { useData } from "./hooks";
import TableVue from "./TableVue.vue";

type Test = {
  data: string;
};
useData();
</script>

<style lang="scss" scoped></style>
