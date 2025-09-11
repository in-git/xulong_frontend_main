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
          <a-split :min="100" v-model:size="right" class="w-full h-full relative" :max="1100">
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
import Contextmenu from "@/components/common/Contextmenu.vue";
import { IStage } from "@/interface/IStage";
import { BaseShape } from "@/types/BaseShape";
import { safeJsonParse } from "@/utils/file";
import ContentVue from "@/views/paint/modules/container/ContentVue.vue";
import { shapeContextmenu } from "@/views/paint/modules/data/contextmenu";
import { dragBoxConfig, selectSet } from "@/views/paint/modules/data/shapes";
import {
  currentStage,
  resetStage,
  setChildCenter,
  setStageInfo,
  setStageSize,
  stageConfig
} from "@/views/paint/modules/data/stage";
import { useMagicKeys } from "@vueuse/core";
import { useRoute } from "vue-router";
import HeaderVue from "./HeaderVue.vue";
import PreviewVue from "./PreviewVue.vue";
import PropsVue from "./PropsVue.vue";
import SidebarVue from "./SidebarVue.vue";
import { cancelEvent, contextmenuData, showPreview } from "./bus";
import CreateTemplate from "./create-template/CreateTemplate.vue";
import { loadFontFamily, loadResolution, resolutionList } from "./init";

const left = ref(0.2);
const right = ref(0.7);
const router = useRoute();
const { Delete } = useMagicKeys();
const showTemplateConfig = ref(false);

/* 给字段打补丁，如果缺少某个字段，则加上 */
// const patchField = (templateList: IShapeProps) => {
//   currentStage.value.components = templateList.map((e: any) => {
//     /* 给动态字段添加补丁，如果之前的模板没有值，则添加默认值 */
//     if (e.type === "d-text") {
//       const object: any = new DynamicText();
//       for (const key in object) {
//         if (!e.hasOwnProperty(key)) {
//           e[key] = object[key];
//         }
//       }
//       return e;
//     }
//     return e;
//   });
// };

const loadData = (stage: IStage) => {
  stageConfig.value.name = stage.name;
  stage.subs.forEach((m: IStage) => {
    m.components.forEach(() => {
      if (m.alias === "a") {
        currentStage.value = m;
      }
    });
  });

  const newTemplate: IStage[] = [
    {
      alias: "a",
      ...stage,
      components: []
    }
  ];
  // if (!stage.version) {
  //   directions[0]?.split(stage.w, stage.h);
  //   currentStage.value = stage;
  //   currentStage.value.subs = newTemplate;
  //   patchField(templateList);
  // }

  if (stage.subs.length === 0) {
    stage.subs = [...newTemplate];
  }

  stageConfig.value = stage;
  stageConfig.value.subs.map((v) => {
    v.components.map((e) => {
      let base = new BaseShape();
      for (const key in base) {
        if (!e.hasOwnProperty(key)) {
          // @ts-ignore
          e[key] = base[key];
        }
      }
      return e;
    });

    return v;
  });

  setChildCenter();
};
const loadTemplate = async () => {
  const queryObj: any = router.query;

  const { lcd, id } = queryObj;
  /* 如果存在模板就加载模板，否则加载本地模板 */
  if (id) {
    let templateInfo: any = {
      templateData: undefined,
      templateName: ""
    };
    if (lcd) {
      const { data } = await getThemeComponent(id);
      templateInfo = data;
    } else {
      const { data } = await getTemplate(id);
      templateInfo = data;
    }
    const { templateData } = templateInfo;

    const { stage } = safeJsonParse(templateData);

    loadData(stage);
  } else {
    // /* 加载本地模板 */
    currentStage.value.components = [];
    resetStage();
    if (resolutionList.value.length === 0) return;
    const { width, height, scale, resolutionId } = resolutionList.value?.[0]!;

    setStageSize(width, height, Number(scale));
    setStageInfo(resolutionId);
    showTemplateConfig.value = true;
  }
};
const isLcd = () => {
  const queryObj: any = router.query;
  stageConfig.value.subs = [];
  const { lcd, id } = queryObj;
  stageConfig.value.templateId = id;

  // currentStage.value.id = id;
  // currentStage.value.lcd = lcd === "1";
  stageConfig.value.lcd = lcd === "1";
};
onMounted(async () => {
  await loadFontFamily();

  window.oncontextmenu = (e) => {
    e.preventDefault();
  };

  const { lcd } = router.query;
  await loadResolution(lcd !== "1" ? "esl" : "lcd");
  loadTemplate();
  isLcd();
});

watch(
  () => stageConfig.value.templateId,
  async (id) => {
    console.log(id);
  }
);
const onDrop = (e: DragEvent) => {
  e.preventDefault();
  if (!e.dataTransfer) return;
  try {
    const { files } = e.dataTransfer;
    let file = files.item(0);
    /* 解析文件内容 */
    if (!file) return;
    if (file.type !== "application/json") {
      return;
    }
    const reader = new FileReader();
    reader.onload = (event) => {
      if (!event.target) return;
      const content = event.target.result as string;
      const templateFile = safeJsonParse(content);
      if (!templateFile.stage) {
        return;
      }

      loadData(templateFile.stage);
    };
    reader.readAsText(file);
  } catch (error) {
    console.log(error);
  }
};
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
}
</style>
