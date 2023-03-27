<template>
  <div class="setting-logo"  @click="pageSetting = true">
    <x-icon name="gear-fill" pointer size="24px"></x-icon>
  </div>

  <x-drag
    class="setting-page shadow"
    id="setting-page"
    title="设置中心"
    icon="gear"
    @onClose="pageSetting = false"
    v-if="pageSetting"
  >
    <div class="px-16 h-100">
      <x-tab v-model:index="tab" :data="tabbar" class="h-100">
        <div data-tab="1">
          <Development class="mt-8 px-16" />
        </div>
        <div data-tab="2">
          <SystemSetting class="mt-8 px-16" />
        </div>
      </x-tab>
    </div>
  </x-drag>
</template>

<script setup lang="ts">
import { ref } from "vue";
import { pageSetting } from ".";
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
