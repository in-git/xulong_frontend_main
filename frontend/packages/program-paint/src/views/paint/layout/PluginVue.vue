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
      <!-- 多媒体 -->
      <MediaShape />
      <!-- 字体高级配置 -->
      <TextAdvance />
      <!-- 模板的信息 -->
      <TemplateInfo />
    </div>

    <!-- 右键菜单 -->
    <ContextmenuPlugin
      v-model:show="contextmenu.show"
      :data="contextmenu.data"
    />
    <!-- 全局提示框 -->
    <!-- <Toast /> -->
    <!-- 动态组件 -->
    <DynamicShape />

    <!-- 共享文档 -->
    <CommonDocument />
    <!-- 命令行 -->
    <Command />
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
