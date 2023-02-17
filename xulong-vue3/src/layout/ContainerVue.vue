<template>
  <div class="container-vue flex flex-col gr-1">
    <HeaderVue />
    <div class="flex px-3 gc-1 flex-1">
      <SidebarVue />
      <!-- 分隔线 -->
      <div class="left-devider"></div>
      <ContentVue class="flex-1" />
      <!-- 分隔线 -->
      <div class="right-devider"></div>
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
}
</style>
