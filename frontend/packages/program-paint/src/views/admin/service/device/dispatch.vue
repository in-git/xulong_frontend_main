<template>
  <div class="flex h-100 gc-8 x-dispatch px-16 py-8">
    <TemplateVue class="flex-1 " />
    <PreviewVue class="flex-2" />
    <GoodsVue class="flex-1" />
  </div>
</template>

<script setup lang="ts">
import { Tag } from "@/api/service/priceTag/types";
import { ref } from "vue";
import TemplateVue from "./template.vue";
import GoodsVue from "./goods.vue";
import PreviewVue from "./preview.vue";
const props = defineProps<{
  tag: Partial<Tag>;
}>();
</script>

<style lang="scss" scoped>
.x-dispatch {
  background-color: #f8f8f8;
}
</style>
