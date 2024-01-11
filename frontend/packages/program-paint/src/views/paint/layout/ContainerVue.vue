<template>
  <div class="container-layout flex flex-col relative" @dragover="cancelEvent" @drop="onDrop">
    <HeaderVue />
    <div class="flex w-100 h-100 flex-1 gc-4">
      <a-split v-model:size="left" class="w-100" :max="600" :min="300">
        <template #first>
          <!-- 边栏区 -->
          <SidebarVue />
        </template>
        <template #second>
          <a-split v-model:size="right" class="w-100 h-100 relative" :max="1100">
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

      <CreateTemplate v-model:show="showTemplateConfig"></CreateTemplate>
      <PluginVue></PluginVue>
    </div>
  </div>
</template>

<script setup lang="ts">
import { getTemplate } from "@/api/service/template/template";
import { dragBoxConfig, selectSet } from "@/data/bus/shapes";
import {
  currentStage,
  resetStage,
  setChildCenter,
  setStageInfo,
  setStageSize,
  stageConfig
} from "@/data/bus/stage";
import { IShapeProps } from "@/interface/shape/IShape";
<<<<<<< HEAD
=======
import { IStage } from "@/interface/shape/IStage";
import { getTheme } from "@/store/modules/system/system.utils";
import { DynamicText } from "@/types/TextShape";
import ContentVue from "@/views/paint/modules/container/ContentVue.vue";
import { useMagicKeys } from "@vueuse/core";
import { onMounted, onUnmounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import HeaderVue from "./HeaderVue.vue";
import PluginVue from "./PluginVue.vue";
import PreviewVue from "./PreviewVue.vue";
import PropsVue from "./PropsVue.vue";
import SidebarVue from "./SidebarVue.vue";
import { cancelEvent, onDrop, showPreview } from "./bus";
import CreateTemplate from "./create-template/CreateTemplate.vue";
import { directions } from "./create-template/create-template";
import { initNickname, loadResolution, resolutionList } from "./init";
>>>>>>> 6f8ddb6623927ac5264b23c604f2841c1cd1fccb

const left = ref(0.2);
const right = ref(0.7);
const router = useRoute();
const { Delete } = useMagicKeys();
const showTemplateConfig = ref(false);

/* 给字段打补丁，如果缺少某个字段，则加上 */
<<<<<<< HEAD
  const patchField = (templateList: IShapeProps) => {
    shapeList.value = templateList.map((e: any) => {
      /* 给动态字段添加补丁，如果之前的模板没有值，则添加默认值 */
      if (e.type === 'd-text') {
        const object: any = new DynamicText();
        // eslint-disable-next-line no-restricted-syntax, guard-for-in
        for (const key in object) {
          // eslint-disable-next-line no-prototype-builtins
          if (!e.hasOwnProperty(key)) {
            e[key] = object[key];
          }
=======
const patchField = (templateList: IShapeProps) => {
  currentStage.value.components = templateList.map((e: any) => {
    /* 给动态字段添加补丁，如果之前的模板没有值，则添加默认值 */
    if (e.type === "d-text") {
      const object: any = new DynamicText();
      // eslint-disable-next-line no-restricted-syntax, guard-for-in
      for (const key in object) {
        // eslint-disable-next-line no-prototype-builtins
        if (!e.hasOwnProperty(key)) {
          e[key] = object[key];
>>>>>>> 6f8ddb6623927ac5264b23c604f2841c1cd1fccb
        }
      }
      return e;
    });
  };
const loadTemplate = async () => {
  const id = router.query.id as string;
  /* 如果存在模板就加载模板，否则加载本地模板 */
  if (id) {
    const templateInfo = await getTemplate(id);

    const { templateData, templateName } = templateInfo.data;

    const { stage, templateList } = JSON.parse(templateData);
    if (!stage.version) {
      directions[0]?.split(stage.w, stage.h);

      currentStage.value = stage;
      currentStage.value.subs = [
        {
          alias: "a",
          ...stage,
          components: templateList
        }
      ];
      patchField(templateList);
    } else {
      stage.subs.forEach((m: IStage) => {
        if (m.alias === "a") {
          currentStage.value = m;
        }
      });
    }

    const tempConfig: any = stageConfig.value;
    // eslint-disable-next-line no-restricted-syntax
    for (const key in tempConfig) {
      // eslint-disable-next-line no-prototype-builtins
      if (stage.hasOwnProperty(key)) {
        tempConfig[key] = stage[key];
      }
    }
    stageConfig.value.id = id;
    stageConfig.value.name = templateName;
    setChildCenter();
  } else {
    // /* 加载本地模板 */
    currentStage.value.components = [];
    // stageConfig.value.id = "";
    resetStage();
    if (resolutionList.value.length === 0) return;
    const { width, height, scale, resolutionId } = resolutionList.value[0]!;
    setStageSize(width, height, Number(scale));
    setStageInfo(resolutionId);
    showTemplateConfig.value = true;
  }
};

onMounted(async () => {
  stageConfig.value.subs = [];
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
  window.oncontextmenu = null;
  currentStage.value.components = [];
});
watch(Delete!, (v) => {
  if (v) {
    currentStage.value.components = currentStage.value.components.filter((e) => {
      return !selectSet.value.has(e.id);
    });
    dragBoxConfig.value.show = false;
  }
});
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
