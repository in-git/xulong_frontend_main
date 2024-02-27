<template>
  <div class="home flex gc-12">
    <div class="card-list flex-2">
      <CardInfo></CardInfo>
    </div>
    <div class="charts flex-1">
      <h1 class="text-bold text-24">Workspace</h1>
    </div>
  </div>
</template>

<script setup lang="ts">
import CardInfo from './card-info/card-info.vue';
</script>

<style lang="scss" scoped>
.home {
  background: #f5f7f9;
  height: 100%;
  padding: 32px;
}
</style>
