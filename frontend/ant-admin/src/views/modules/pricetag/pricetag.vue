<template>
  <div class="tag py-12">
    <HeadVue></HeadVue>
    <TableVue></TableVue>

    <TagForm v-if="showTagForm"></TagForm>
  </div>
</template>

<script setup lang="ts">
import TagForm from './form/TagForm.vue';
import { showTagForm } from './form/data';
import HeadVue from './head/Head.vue';
import TableVue from './table/Table.vue';
</script>

<style lang="scss" scoped>
.tag {
  height: 100%;
  overflow-y: auto;
}
</style>
