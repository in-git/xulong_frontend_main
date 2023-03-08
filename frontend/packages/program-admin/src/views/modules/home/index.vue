<template>
  <div class="home-page p-4 flex flex-col">
    <div class="page-header flex justify-between">
      <h3>HELLO ROBART</h3>
      <div class="flex gc-4 align-center">
        <x-icon icon="search" button></x-icon>
        <x-icon icon="house" button></x-icon>
        <a-divider type="vertical"></a-divider>
        <a-avatar></a-avatar>
      </div>
    </div>
    <a-divider class="mt-4"></a-divider>
    <div class="dashboard gc-4 flex-1 flex">
      <!-- 状态列表 -->
      <StatusList />
      <!-- 快速预览 -->
      <QuickStart class="flex-1" />
    </div>
  </div>
</template>

<script setup lang="ts">
import QuickStart from "./QuickStart.vue";
import StatusList from "./StatusList.vue";
</script>

<style lang="scss" scoped>
.home-page {
  width: 100%;
  height: 100%;
  background-color: white;
  border: 1px solid #eee;
  border-radius: $radius-lg;
  .dashboard {
  }
  .card-continer {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(40%, 1fr));
    li {
      height: 78px;
      flex-wrap: wrap;
      background-color: white;
      border-radius: $radius-lg;
    }
  }
  .info-container {
    background-color: $primary;
    height: 240px;
    border-radius: $radius-lg;
  }
}
</style>
