<template>
  <div class="setting-logo" @click="pageSetting = true">
    <x-icon name="gear-fill" pointer size="24px"></x-icon>
  </div>

  <div
    class="setting-page shadow"
    data-shape
    v-draggable="true"
    v-if="pageSetting"
  >
    <div>
      <div class="flex justify-between align-center px-2 page-header" data-drag>
        <div>
          <x-icon name="gear"></x-icon>
          <span>设置中心</span>
        </div>
        <div>
          <x-icon name="x-lg" pointer @click="pageSetting = false"></x-icon>
        </div>
      </div>
      <div class="mt-2 px-2">
        <x-tab v-model:index="tab" :data="tabbar">
          <div data-tab="1">
            <Development class="mt-2 px-2" />
          </div>
          <div data-tab="2">
            <SystemSetting class="mt-2 px-2" />
          </div>
        </x-tab>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { pageSetting } from "@/layout/bus";
import { ref } from "vue";
import Development from "./pagesetting/Development.vue";
import SystemSetting from "./pagesetting/SystemSetting.vue";
const tab = ref(0);
const tabbar = ref([
  {
    title: "开发人员",
  },
  {
    title: "页面设置",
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
.page-header {
  background-color: #333;
  line-height: 42px;
  color: white;
  border-top-left-radius: $radius-small;
  border-top-right-radius: $radius-small;
}
</style>
