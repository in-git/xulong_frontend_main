<template>
  <div class="container-layout flex flex-col relative" @dragover="cancelEvent" @drop="onDrop">
    <HeaderVue />
    <div class="flex w-full h-full flex-1 gap-2">
      <a-split v-model:size="left" class="w-full" :max="600" :min="300">
        <template #first>
          <!-- 边栏区 -->
          <SidebarVue />
        </template>
        <template #second>
          <a-split :min="0" v-model:size="right" class="w-full h-full relative" :max="1100">
            <template #first>
              <!-- 图层区域 -->
              <ContentVue class="h-full" />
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
      <Contextmenu :menus="shapeContextmenu" :x="contextmenuData.x" :y="contextmenuData.y" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { getTemplate } from "@/api/service/template/template";
import { getThemeComponent } from "@/api/service/theme-coms/theme.coms";
import { dragBoxConfig, selectSet } from "@/data/bus/shapes";
import Contextmenu from "../components/Contextmenu.vue";
import {
  currentStage,
  resetStage,
  setChildCenter,
  setStageInfo,
  setStageSize,
  stageConfig
} from "@/data/bus/stage";
import { IShapeProps } from "@/interface/shape/IShape";
import { IStage } from "@/interface/shape/IStage";
import { DynamicText } from "@/types/TextShape";
import ContentVue from "@/views/paint/modules/container/ContentVue.vue";
import { useMagicKeys } from "@vueuse/core";
import { useRoute } from "vue-router";
import HeaderVue from "./HeaderVue.vue";
import PreviewVue from "./PreviewVue.vue";
import PropsVue from "./PropsVue.vue";
import SidebarVue from "./SidebarVue.vue";
import { cancelEvent, contextmenuData, onDrop, showPreview } from "./bus";
import CreateTemplate from "./create-template/CreateTemplate.vue";
import { directions } from "./create-template/create-template";
import { loadFontFamily, loadResolution, resolutionList } from "./init";
import { shapeContextmenu } from "@/data/shapes/contextmenu";

const left = ref(0.2);
const right = ref(0.7);
const router = useRoute();
const { Delete } = useMagicKeys();
const showTemplateConfig = ref(false);

/* 给字段打补丁，如果缺少某个字段，则加上 */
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
        }
      }
      return e;
    }
    return e;
  });
};

type RouterQuery = {
  lcd: "1" | "0";
  id: string;
  isSub: "1";
};
const loadTemplate = async () => {
  const queryObj = router.query as RouterQuery;
  /* 如果存在模板就加载模板，否则加载本地模板 */
  const { lcd, isSub, id } = queryObj;
  if (id) {
    const templateInfo = {
      templateData: "",
      templateName: ""
    };
    if (lcd) {
      const { data } = await getThemeComponent(queryObj.id);
      // templateInfo.templateData = data.templateData;
      // templateInfo.templateName = data.templateName;
      Object.assign(templateInfo, data);
    } else {
      const { data } = await getTemplate(queryObj.id);
      // templateInfo.templateData = data.templateData;
      // templateInfo.templateName = data.templateName;
      Object.assign(templateInfo, data);
    }
    console.log(templateInfo);

    const { templateData, templateName } = templateInfo;

    const { stage, templateList } = JSON.parse(templateData);

    const newTemplate = [
      {
        alias: "a",
        ...stage,
        components: templateList
      }
    ];
    if (!stage.version) {
      directions[0]?.split(stage.w, stage.h);
      currentStage.value = stage;
      currentStage.value.subs = newTemplate;
      patchField(templateList);
    }

    if (stage.subs.length === 0) {
      stage.subs = [...newTemplate];
    }
    stage.subs.forEach((m: IStage) => {
      if (m.alias === "a") {
        currentStage.value = m;
      }
    });
    const tempConfig: any = stageConfig.value;
    // eslint-disable-next-line no-restricted-syntax
    for (const key in tempConfig) {
      // eslint-disable-next-line no-prototype-builtins
      if (stage.hasOwnProperty(key)) {
        tempConfig[key] = stage[key];
      }
    }
    currentStage.value.id = queryObj.id;
    stageConfig.value.lcd = !!queryObj.lcd;

    currentStage.value.lcd = !!queryObj.lcd;
    stageConfig.value.name = templateName;
    stageConfig.value.id = queryObj.id;

    setChildCenter();
  } else {
    // /* 加载本地模板 */
    currentStage.value.components = [];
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
  await loadFontFamily();
  window.oncontextmenu = (e) => {
    e.preventDefault();
  };

  await loadResolution();
  loadTemplate();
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
  position: fixed;
  top: 0;
  left: 0;
  z-index: 10000;
}
</style>
