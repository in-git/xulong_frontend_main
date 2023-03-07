<template>
  <div class="container-layout flex flex-col relative">
    <HeaderVue />
    <div class="flex w-100 h-100 flex-1 gc-1">
      <!-- 边栏区 -->
      <SidebarVue
        :style="{ width: leftFlex + 'px' }"
        v-model:leftFlex="leftFlex"
      />
      <!-- 内容区 -->
      <ContentVue class="flex-1" />
      <!-- 属性=区 -->
      <PropsVue
        :style="{ width: rightFlex + 'px' }"
        v-model:rightFlex="rightFlex"
      />
      <!-- <ShapeTools /> -->
      <PreviewVue v-if="showPreview" />
      <!-- 登陆区 -->
      <LoginVue v-show="showLogin" />
      <!-- 插件区 -->
      <PluginVue />
    </div>
  </div>
</template>

<script setup lang="ts">
import "in-less";
import "@/assets/style/index.scss";

import "@/event/index";
import "@/api/service/index";

import HeaderVue from "./HeaderVue.vue";
import ContentVue from "../modules/container/ContentVue.vue";
import PreviewVue from "./PreviewVue.vue";
import SidebarVue from "./SidebarVue.vue";
import PropsVue from "./PropsVue.vue";
import { onMounted, ref } from "vue";
import { showPreview, showLogin } from "./bus";
import LoginVue from "./LoginVue.vue";
import PluginVue from "./PluginVue.vue";
import { showNotepad } from "@/plugins/notepad";
import { tips } from "@/data/system/tips";
import { loadResolution, loadTemplate } from "./init";
import { toggleTips } from "@/store/utils/system";
import { systemStore } from "@/store/modules/system";
import { storeToRefs } from "pinia";
onMounted(async () => {
  /* 初始化画布，在其他地方初始化，可能因为V-IF的缘故不能加载出来 */
  await loadResolution();
  loadTemplate();
});
const leftFlex = ref(300);
const rightFlex = ref(300);

if (storeToRefs(systemStore()).showTips.value) {
  showNotepad("快捷键提示", tips);
  toggleTips(false);
}
</script>
<script lang="ts">
import { components } from "@/components/index";

export default {
  component: {
    ...components,
  },
};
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
