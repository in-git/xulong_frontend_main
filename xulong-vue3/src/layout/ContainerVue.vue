<template>
  <div class="container-layout flex flex-col relative">
    <HeaderVue />
    <div class="flex w-100 h-100 flex-1 gc-1">
      <SidebarVue
        :style="{ width: leftFlex + 'px' }"
        v-model:leftFlex="leftFlex"
      />
      <!-- 内容区 -->
      <ContentVue class="flex-1" />
      <PropsVue
        :style="{ width: rightFlex + 'px' }"
        v-model:rightFlex="rightFlex"
      />
      <ContainerShortcut />
    </div>
  </div>
</template>

<script setup lang="ts">
import HeaderVue from "./HeaderVue.vue";
import ContentVue from "../modules/container/ContentVue.vue";
import SidebarVue from "./SidebarVue.vue";
import PropsVue from "./PropsVue.vue";
import { ref } from "vue";
import ContainerShortcut from "@/modules/container/ContainerShortcut.vue";
const leftFlex = ref(400);
const rightFlex = ref(400);
</script>

<style lang="scss" scoped>
.container-layout {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  user-select: none;
  background-color: #ededed;
  .left-divider,
  .right-divider {
    height: 100%;
    background-color: black;
    width: 4px;
    cursor: ew-resize;
    position: absolute;
    top: 0;
  }
}
</style>
