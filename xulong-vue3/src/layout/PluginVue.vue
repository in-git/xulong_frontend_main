<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <div data-shape>
      <component
        v-for="item in componentList"
        :is="item.component"
        :key="item.name"
      ></component>
      <!-- 专门处理HTTP请求错误 -->
      <HttpWarning />
      <!-- 页面设置 -->
      <PageSetting />
      <FullscreenLoading v-if="showFullscreenLoading" />
    </div>
  </div>
</template>

<script setup lang="ts">
import HttpWarning from "@/modules/components/warning/HttpWarning.vue";
import { componentList, showFullscreenLoading } from "@/modules/plugin/bus";
import FullscreenLoading from "@/modules/plugin/FullscreenLoading.vue";
import PageSetting from "@/modules/plugin/PageSetting.vue";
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
