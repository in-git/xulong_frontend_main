<template>
  <div class="fixed x-plugin">
    <!-- 右键菜单 -->
    <ContextmenuPlugin v-model:show="contextmenu.show" :data="contextmenu.data" />
    <!-- 全局提示框 -->
  </div>
</template>

<script setup lang="ts">
import ContextmenuPlugin from "@/plugins/contextmenu/ContextmenuPlugin.vue";
import { contextmenu } from "@/plugins/contextmenu/contextmenu";
</script>

<style lang="scss" scoped>
.x-plugin {
  width: 100vw;
  height: 100vh;
  pointer-events: none;
  z-index: 1000;
  * {
    pointer-events: initial;
  }
}
</style>
