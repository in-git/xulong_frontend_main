<template>
  <div v-if="currentRouter">
    <a-tabs
      v-model:active-key="currentRouter.key"
      type="card-gutter"
      :editable="true"
      auto-switch
      @tab-click="changeRouter"
    >
      <a-tab-pane v-for="item of routerList" :key="item.key" :title="item.title" :closable="false">
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { changeRouter, currentRouter, routerList } from "./data";
</script>

<style lang="scss" scoped>
:deep(.arco-tabs-content) {
  display: none;
}
</style>
