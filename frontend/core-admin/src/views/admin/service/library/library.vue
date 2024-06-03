<template>
  <div class="flex h-100 gc-8 flex-col library relative">
    <CardHead></CardHead>
    <CardVue></CardVue>
    <a-drawer
      v-model:visible="showLibraryForm"
      title="Create"
      width="400px"
      popup-container=".main-layout"
      :footer="false"
    >
      <FormVue></FormVue>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import CardVue from "./card/Card.vue";
import CardHead from "./card/CardHead.vue";
import { showLibraryForm } from "./data/form";
import FormVue from "./form/Form.vue";
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
:deep(.arco-badge) {
  z-index: 0;
}
</style>
