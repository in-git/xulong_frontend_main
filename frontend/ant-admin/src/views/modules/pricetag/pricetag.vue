<template>
  <div class="tag py-12">
    <HeadVue></HeadVue>
    <TableVue></TableVue>
  </div>
</template>

<script setup lang="ts">
import HeadVue from './head/Head.vue';
import TableVue from './table/Table.vue';
</script>

<style lang="scss" scoped>
.tag {
  height: 100%;
  overflow-y: auto;
}
</style>
