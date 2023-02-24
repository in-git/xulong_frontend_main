<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <TextAdvance v-if="showTextAdvance" />
  </div>
</template>

<script setup lang="ts">
import { showTextAdvance } from "@/modules/plugin/bus";
import TextAdvance from "@/modules/plugin/TextAdvance.vue";
</script>

<style lang="scss" scoped>
.x-plugin {
  width: 100vw;
  height: 100vh;
  pointer-events: none;
  z-index: 100;
  * {
    pointer-events: initial;
  }
}
</style>