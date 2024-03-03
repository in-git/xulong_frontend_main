<template>
  <div class="home flex">
    <div class="card-list flex-2">
      <CardInfo></CardInfo>
    </div>
    <div class="charts flex-1">
      <h1 class="text-bold text-24 mb-24">Workspace</h1>
      <WorkspaceVue></WorkspaceVue>
    </div>
  </div>
</template>

<script setup lang="ts">
import CardInfo from './card-info/card-info.vue';
import WorkspaceVue from './workspace/Workspace.vue';
</script>

<style lang="scss" scoped>
.home {
  background: #f5f7f9;
  height: 100%;
  padding: 24px;
  gap: 24px;
  overflow-y: auto;
  padding-top: 0;
}
</style>
