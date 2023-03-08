<template>
  <div class="quick-start flex-1 w-100 flex flex-col gr-4">
    <div class="banner flex align-center">
      <div class="text-white px-4">快速开始</div>
    </div>
    <div class="data-list px-4 flex flex-1 gc-4">
      <div class="flex-1 flex flex-col gr-4">
        <div class="dispatch-list">下发列表</div>
        <div class="station-list flex-1">基站列表</div>
      </div>
      <div class="flex-2">
        <div class="goods-list">商品列表</div>
      </div>
    </div>
  </div>
</template>

<script setup></script>

<style lang="scss" scoped>
.quick-start {
  background-color: #f9f8f9;
  .banner {
    height: 64px;
    background-color: $dark;
    border-top-right-radius: $radius-lg;
    border-top-left-radius: $radius-lg;
  }
  .data-list {
  }
  .dispatch-list {
    height: 300px;
    background-color: white;
  }
  .station-list {
    background-color: white;
  }
  .goods-list {
    background-color: white;
    height: 100%;
  }
}
</style>
