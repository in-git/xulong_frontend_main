<template>
  <div class="setting-logo">
    <x-icon name="gear-fill" pointer size="24px"></x-icon>
  </div>

  <div class="setting-page shadow" data-shape v-draggable="true">
    <div class="header py-2">
      <div class="flex justify-between align-center px-2" data-drag>
        <div>
          <x-icon name="gear"></x-icon>
          <span>页面设置</span>
        </div>
        <div>
          <x-icon name="x-lg"></x-icon>
        </div>
      </div>
      <hr />
      <div class="mt-2 px-4">
        <x-tab :data="tabbar"> </x-tab>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from "vue";

const tabbar = ref([
  {
    title: "导出",
  },
  {
    title: "导入",
  },
]);
</script>

<style lang="scss" scoped>
%position {
  right: 80px;
  position: absolute;
  z-index: 40;
}
.setting-logo {
  @extend %position;
  height: 48px;
  bottom: 72px;
}
.setting-page {
  @extend %position;
  width: 300px;
  height: 400px;
  bottom: 140px;
  background-color: white;
  border-radius: $radius-small;
}
.card {
  border: 1px solid #eee;
}
</style>
