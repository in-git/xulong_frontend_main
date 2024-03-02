<template>
  <div class="router-tabs">
    <a-tabs type="editable-card" hideAdd>
      <a-tab-pane
        :closable="item.closeable"
        :tab="item.title"
        v-for="item in routerHistory"
        :key="item.name"
      ></a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup lang="ts">
import { routerHistory } from './tabs';
</script>

<style lang="scss" scoped>
.router-tabs {
  height: 48px;
  line-height: 48px;
  background: #f8f8f8;
}
</style>
