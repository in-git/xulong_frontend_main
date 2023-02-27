<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <div data-shape>
      <component
        v-for="item in componentList"
        :is="item.component"
        :key="item.name"
      ></component>
      <WainingPanel v-if="warningConfig.show" v-bind="warningConfig" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { warningConfig } from "@/modules/plugin/bus";

import { componentList } from "@/modules/plugin/bus";
import WainingPanel from "@/modules/plugin/WainingPanel.vue";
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
