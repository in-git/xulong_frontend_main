<template>
  <div class="flex gc-8 px-16">
    <TemplateVue class="flex-1" />
    <PreviewVue class="flex-2" />
    <GoodsVue class="flex-1" />
  </div>
</template>

<script setup lang="ts">
import GoodsVue from "./goods.vue";
import PreviewVue from "./preview.vue";
import TemplateVue from "./templateVue.vue";
</script>
