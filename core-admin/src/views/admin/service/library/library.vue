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
import { DICT_ENUM } from "@/enum/dict.enum";
import { onMounted } from "vue";
import { getOptions } from "@/data/system/options.actions";
import CardVue from "./card/Card.vue";
import CardHead from "./card/CardHead.vue";
import { showLibraryForm } from "./data/form";
import FormVue from "./form/Form.vue";
import { getMaterialCategory, typeOptions } from "./data/options";

onMounted(async () => {
  typeOptions.value = await getOptions(DICT_ENUM.MATERIAL_TYPE, "素材库");
  getMaterialCategory();
});
</script>

<style lang="scss" scoped>
:deep(.arco-card-header) {
  border: none;
}
:deep(.arco-badge) {
  z-index: 0;
}
</style>
