<template>
  <div class="setting-logo" @click="pageSetting = true">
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
    <a-tabs default-active-key="1">
      <a-tab-pane key="1" title="开发人员">
        <Development class="mt-8 px-16" />
      </a-tab-pane>
    </a-tabs>
  </x-drag>
</template>

<script setup lang="ts">
import { pageSetting } from ".";
import Development from "./pagesetting/Development.vue";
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
