<template>
  <div class="template-container">
    <TableVue :table="table" :query="query"></TableVue>
    <a-modal v-model:visible="showForm" width="500px" :footer="false" :mask-closable="false">
      <FormVue></FormVue>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { showForm } from "./data/form";
import FormVue from "./form/Form.vue";
import TableVue from "./table/table.vue";
const form = ref();
const query = useQuery();
const table = useTable<any>();
</script>

<style lang="scss" scoped></style>
