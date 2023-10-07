<template>
  <div class="container-layout flex flex-col relative">
    <HeaderVue />
    <div class="flex w-100 h-100 flex-1 gc-4">
      <a-split v-model:size="left" class="w-100" :max="600" :min="300">
        <template #first>
          <!-- 边栏区 -->
          <SidebarVue />
        </template>
        <template #second>
          <a-split
            v-model:size="right"
            class="w-100 h-100 relative"
            :max="1100"
          >
            <template #first>
              <!-- 图层区域 -->
              <ContentVue class="h-100" />
            </template>
            <template #second>
              <!-- 属性区 -->
              <PropsVue />
            </template>
          </a-split>
        </template>
      </a-split>
      <PreviewVue v-if="showPreview" />
      <!-- 登陆区 -->
      <LoginVue v-show="showLogin" />
      <!-- 插件区 -->
      <PluginVue />
      <!--  -->
      <a-modal
        v-model:visible="showTemplateConfig"
        :mask-closable="false"
        :hide-cancel="true"
        :closable="false"
        width="400px"
      >
        <NewTemplate></NewTemplate>
      </a-modal>
    </div>
  </div>
</template>

<script setup lang="ts">
import ContentVue from "@/views/paint/modules/container/ContentVue.vue";
import HeaderVue from "./HeaderVue.vue";
import PreviewVue from "./PreviewVue.vue";
import SidebarVue from "./SidebarVue.vue";
import PropsVue from "./PropsVue.vue";
import { onMounted, onUnmounted, ref } from "vue";
import { showPreview, showLogin } from "./bus";
import LoginVue from "./LoginVue.vue";
import PluginVue from "./PluginVue.vue";
import { initNickname, loadResolution, resolutionlist } from "./init";
import { getTheme } from "@/store/modules/system/system.utils";
import { getTemplate } from "@/api/service/template/template";
import { shapeList } from "@/data/bus/shapes";
import NewTemplate from "./NewTemplate.vue";
import {
  stageConfig,
  setStageSize,
  setStageInfo,
  resetStage,
} from "@/data/bus/stage";
import { fullscreenLoading } from "@/plugins/fullscreen-loading";
import { useRoute } from "vue-router";
import { DynamicText } from "@/types/TextShape";
import { IShapeProps } from "@/interface/shape/IShape";
import { isUndefined } from "lodash";

const left = ref(0.2);
const right = ref(0.7);
const router = useRoute();

const showTemplateConfig = ref(false);

/* 给字段打补丁，如果缺少某个字段，则加上 */
const patchField = (templateList: IShapeProps) => {
  shapeList.value = templateList.map((e: any) => {
    /* 给动态字段添加补丁，如果之前的模板没有值，则添加默认值 */
    if (e.type === "d-text") {
      const object: any = new DynamicText();
      for (const key in object) {
        if (isUndefined(e[key])) {
          e[key] = object[key];
        }
      }
    }
    return e;
  });
};
const loadTemplate = async () => {
  const id = router.query.id as string;
  /* 如果存在模板就加载模板，否则加载本地模板 */
  if (id) {
    var templateInfo = await getTemplate(id);
    var { templateData } = templateInfo.data;

    const templateName = templateInfo.data.templateName;
    const { templateList, stage } = JSON.parse(templateData);

    patchField(templateList);
    let tempConfig: any = stageConfig.value;

    for (const key in tempConfig) {
      if (stage.hasOwnProperty(key)) {
        tempConfig[key] = stage[key];
      }
    }
    stageConfig.value.id = id;
    stageConfig.value.name = templateName;
  } else {
    // /* 加载本地模板 */
    shapeList.value = [];
    // stageConfig.value.id = "";
    resetStage();
    if (resolutionlist.value.length === 0) return;
    var { width, height, scale, resolutionId } = resolutionlist.value[0];
    setStageSize(width, height, Number(scale));
    setStageInfo(resolutionId);
    showTemplateConfig.value = true;
  }
  fullscreenLoading.value = false;
};

onMounted(async () => {
  window.oncontextmenu = (e) => {
    e.preventDefault();
  };
  initNickname();
  /* 初始化画布，在其他地方初始化，可能因为V-IF的缘故不能加载出来 */
  await loadResolution();
  loadTemplate();
  const theme = getTheme();
  document.body.setAttribute("arco-theme", theme.value || "dark");
});
onUnmounted(() => {
  window.oncontextmenu = null
});
// if (storeToRefs(systemStore()).showTips.value) {
//   showNotepad("快捷键提示", tips);
//   toggleTips(false);
// }
</script>
<style lang="scss" scoped>
.container-layout {
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  user-select: none;
  background-color: #ededed;
}
</style>
