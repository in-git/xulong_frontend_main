<template>
  <div class="flex h-100 p-8 gc-8 flex-col library relative">
    <CardHead></CardHead>
    <CardVue></CardVue>
    <a-drawer
      v-model:visible="showLibraryForm"
      title="创建"
      width="400px"
      popup-container=".library"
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
.library {
  overflow-y: auto;
  height: 100%;
}
::v-deep(.arco-card-header) {
  border: none;
}
</style>
