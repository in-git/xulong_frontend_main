import { ref } from "vue";

// eslint-disable-next-line import/no-cycle
import { currentStage, stageConfig } from "@/data/bus/stage";
import { IShapeProps } from "@/interface/shape/IShape";
import { IStage } from "@/interface/shape/IStage";
import { createImage } from "@/store/events/shape.create";
import { toBase64, toText } from "@/utils/file";
import { isImage } from "@/utils/reg";
/* 是否显示预览页面 */
export const showPreview = ref(false);

/* 是否显示登录页面 */
export const showLogin = ref(false);
/* 打开用户中心 */
export const showUserInfo = ref(false);

export const forbiddenPaster = ref(false);
export const tipsModal = ref(false);

export const copyScreen = ref<IShapeProps[]>();
/**
 * 注释: 导入文件或者图片
 *
 * */
export const onDrop = async (e: DragEvent) => {
  e.preventDefault();
  /* 处理导入的文件 */
  if (!e.dataTransfer) return;
  try {
    const templateFile = JSON.parse(e.dataTransfer.getData("template-data"));
    currentStage.value.components = templateFile.shapeList;
    stageConfig.value = templateFile.stage;
  } catch (error) {
    // console.log(error);
  }

  const { files } = e.dataTransfer;
  /* 处理JSON */
  if (files.length === 1) {
    try {
      const file = files[0];
      const json = await toText(file!);
      const data: IStage = JSON.parse(json);

      // currentStage.value = data;
      console.log("data=====", data);
      stageConfig.value = data;
      currentStage.value = data.subs[0]!;
      stageConfig.value.w = currentStage.value.w;
      stageConfig.value.h = currentStage.value.h;
      // data.subs.forEach((v: IStage) => {
      //   if (v.alias === "a") {
      //     console.log(v);

      //     currentStage.value.components = v.components;
      //   }
      // });

      // splitScreen(data.w, data.h);
      /* add this code */
      stageConfig.value.id = "";
    } catch (error) {
      // 没有导入正确的数据
      console.log(error);
    }
  }
  Array.from(files).forEach(async (file) => {
    if (isImage(file.name)) {
      const src = await toBase64(file);
      createImage(src);
    }
  });
};

export const cancelEvent = () => {
  const e = window.event as Event;
  e.preventDefault();
};
