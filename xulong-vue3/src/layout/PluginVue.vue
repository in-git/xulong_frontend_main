<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <div data-shape>
      <component
        v-for="item in componentList"
        :is="item.component"
        :key="item.name"
      ></component>
      <HttpWarning />
    </div>
  </div>
</template>

<script setup lang="ts">
import HttpWarning from "@/modules/components/warning/HttpWarning.vue";
import { componentList } from "@/modules/plugin/bus";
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
