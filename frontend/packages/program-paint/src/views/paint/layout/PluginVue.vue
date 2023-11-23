<template>
  <div class="fixed x-plugin">
    <!-- 专门注册插件的一个组件 -->
    <div data-shape>
      <!-- 全局记事本 -->
      <Notepad />
      <!-- 多媒体 -->
      <MediaShape />

      <!-- 模板的信息 -->
      <TemplateInfo />
    </div>

    <!-- 右键菜单 -->
    <ContextmenuPlugin
      v-model:show="contextmenu.show"
      :data="contextmenu.data"
    />
    <!-- 全局提示框 -->
    <!-- 动态组件 -->
    <DynamicShape />
    <PageSetting></PageSetting>
  </div>
</template>

<script setup lang="ts">
  import ContextmenuPlugin from '@/plugins/contextmenu/ContextmenuPlugin.vue';
  import { contextmenu } from '@/plugins/contextmenu/contextmenu';
  import DynamicShape from '@/plugins/dynamic-shape/DynamicShape.vue';
  import MediaShape from '@/plugins/media/MediaShape.vue';
  import Notepad from '@/plugins/notepad/Notepad.vue';
  import PageSetting from '@/plugins/page-setting/PageSetting.vue';
  import TemplateInfo from '@/plugins/template-info/TemplateInfo.vue';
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
