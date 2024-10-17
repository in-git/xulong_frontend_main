<template>
  <div class="container-layout flex flex-col relative" @dragover="cancelEvent" @drop="onDrop">
    <HeaderVue />
    <div class="flex w-full h-full flex-1 gap-x-4">
      <!-- 边栏区 -->
      <SidebarVue />
      <ContentVue class="h-full" />
      <PropsVue />
    </div>
    <PreviewVue v-if="showPreview" />
    <CreateTemplate v-model:show="showTemplateConfig"></CreateTemplate>
  </div>
</template>

<script setup lang="ts">
import { useMagicKeys } from '@vueuse/core';
import { onMounted, onUnmounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import HeaderVue from './HeaderVue.vue';
import PreviewVue from './PreviewVue.vue';
import PropsVue from './PropsVue.vue';
import SidebarVue from './SidebarVue.vue';
import { cancelEvent, onDrop, showPreview } from './bus';
import CreateTemplate from './create-template/CreateTemplate.vue';
import { directions } from './create-template/create-template';
import { loadResolution, resolutionList } from './init';
import { getTemplate } from '@/api/modules/esl/template';
import { getThemeComponent } from '@/api/modules/lcd/theme.components';
import {
  currentStage,
  stageConfig,
  setChildCenter,
  resetStage,
  setStageSize,
  setStageInfo,
} from '../data/stage';
import { type IShapeProps } from '../types/IShape';
import { DynamicText } from '../types/TextShape';
import { dragBoxConfig, selectSet } from '../data/shapes';
import type { IStage } from '../types/IStage';
import ContentVue from '../modules/container/ContentVue.vue';

const router = useRoute();
const { Delete } = useMagicKeys();
const showTemplateConfig = ref(false);

/* 给字段打补丁，如果缺少某个字段，则加上 */
const patchField = (templateList: IShapeProps) => {
  currentStage.value.components = templateList.map((e: any) => {
    /* 给动态字段添加补丁，如果之前的模板没有值，则添加默认值 */
    if (e.type === 'd-text') {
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
const loadTemplate = async () => {
  const queryObj: any = router.query;
  /* 如果存在模板就加载模板，否则加载本地模板 */

  if (queryObj.id) {
    const templateInfo: any = {
      templateData: undefined,
      templateName: '',
    };
    if (queryObj.lcd) {
      const { data } = await getThemeComponent(queryObj.id);
      templateInfo.templateData = data.data.templateData;
      templateInfo.templateName = data.data.templateName;
    } else {
      const { data } = await getTemplate(queryObj.id);
      templateInfo.templateData = data.data.templateData;
      templateInfo.templateName = data.data.templateName;
    }
    const { templateData, templateName } = templateInfo;

    const { stage, templateList } = JSON.parse(templateData);

    const newTemplate = [
      {
        alias: 'a',
        ...stage,
        components: templateList,
      },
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
      if (m.alias === 'a') {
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
  window.oncontextmenu = e => {
    e.preventDefault();
  };

  /* 初始化画布，在其他地方初始化，可能因为V-IF的缘故不能加载出来 */
  await loadResolution();
  loadTemplate();
});

onUnmounted(() => {
  window.oncontextmenu = null;
  currentStage.value.components = [];
});

watch(Delete!, v => {
  if (v) {
    currentStage.value.components = currentStage.value.components.filter((e: any) => {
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
  background-color: var(--background-color);
  position: fixed;
  top: 0;
  left: 0;
  z-index: 100;
}
</style>
