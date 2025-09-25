<template>
  <div class="template-container">
    <Group></Group>
    <a-modal :title="t['操作']" fullscreen v-model:visible="displayDetail">
      <TableVue />
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import Group from "./group/Group.vue";
import { displayDetail } from "./group/table";
import TableVue from "./table/table.vue";

const t = translate("公共模块");
</script>

<style lang="scss" scoped></style>
