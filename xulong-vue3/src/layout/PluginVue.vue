<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <div data-shape>
      <!-- 专门处理HTTP请求错误 -->
      <HttpWarning />
      <!-- 页面设置 -->
      <PageSetting />
      <FullscreenLoading />
      <!-- 全局记事本 -->
      <Notepad />
      <MediaShape />
      <TextAdvance />
      <TemplateInfo />
    </div>
    <ContextmenuPlugin
      v-model:show="contextmenu.show"
      :data="contextmenu.data"
    />
    <Toast />
    <DynamicShape />
  </div>
</template>

<script setup lang="ts">
import { contextmenu } from "@/plugins/contextmenu/contextmenu";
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
