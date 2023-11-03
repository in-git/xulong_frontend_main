<template>
  <div class="flex gc-8 px-16">
    <TemplateVue class="flex-1" />
    <PreviewVue class="flex-2" />
    <GoodsVue class="flex-1" />
  </div>
</template>

<script setup lang="ts">
  import TemplateVue from './template.vue';
  import GoodsVue from './goods.vue';
  import PreviewVue from './preview.vue';
</script>

<style lang="scss" scoped></style>
