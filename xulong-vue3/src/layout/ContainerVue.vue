<template>
  <div class="container-vue flex flex-col">
    <HeaderVue />
    <div class="flex px-3 flex-1">
      <SidebarVue />
      <!-- 分隔线 -->
      <div class="left-divider"></div>
      <ContentVue class="flex-1" />
      <!-- 分隔线 -->
      <div class="right-divider"></div>
      <PropsVue />
    </div>
  </div>
</template>

<script setup lang="ts">
import HeaderVue from "./HeaderVue.vue";
import ContentVue from "./ContentVue.vue";
import SidebarVue from "./SidebarVue.vue";
import PropsVue from "./PropsVue.vue";
</script>

<style lang="scss" scoped>
.container-vue {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background-color: #f8f8f8;
  .left-divider,
  .right-divider {
    height: 100%;
    background-color: black;
    flex-basis: 4px;
  }
}
</style>
