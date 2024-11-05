<template>
  <div class="template-container">
    <Group></Group>
    <a-modal :footer="false" fullscreen v-model:visible="displayDetail">
      <TableVue />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { displayDetail } from "./group/table";
import Group from "./group/Group.vue";
import TableVue from "./table/table.vue";
</script>

<style lang="scss" scoped></style>
