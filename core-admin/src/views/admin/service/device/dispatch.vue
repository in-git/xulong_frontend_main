<template>
  <div class="flex gap-8 overflow-hidden">
    <TemplateVue />
    <PreviewVue />
    <GoodsVue />
  </div>
</template>

<script setup lang="ts">
import GoodsVue from "./goods.vue";
import PreviewVue from "./preview.vue";
import TemplateVue from "./templateVue.vue";
</script>
