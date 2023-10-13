import { ref } from "vue";
/* 是否显示预览页面 */
export const showPreview = ref(false);

/* 是否显示登录页面 */
export const showLogin = ref(false);
/* 打开用户中心 */
export const showUserInfo = ref(false);

export const forbiddenPaster = ref(false);
export const tipsModal = ref(false)

import { stageConfig } from "@/data/bus/stage";
import { shapeList } from "@/data/bus/shapes";
import { createImage } from "@/store/events/shape.create";
import { toBase64, toText } from "@/utils/file";
import { isImage } from "@/utils/reg";

/**
 * 注释: 导入文件或者图片
 *
 * */
export const onDrop = async (e: DragEvent) => {
  e.preventDefault();
  /* 处理导入的文件 */
  if (!e.dataTransfer) return;
  try {
    var templateFile = JSON.parse(e.dataTransfer.getData("template-data"));
    shapeList.value = templateFile.shapeList;
    stageConfig.value = templateFile.stage;
  } catch (error) { }

  var files = e.dataTransfer.files;
  /* 处理JSON */
  if (files.length == 1) {
    try {
      var file = files[0];
      var json = await toText(file);
      var data = JSON.parse(json);

      shapeList.value = data.shapeList || data.templateList;
      stageConfig.value = data.stage;

      /* add this code */
      stageConfig.value.id = "";

    } catch (error) {
      // 没有导入正确的数据
    }
  }
  Array.from(files).forEach(async (file) => {
    if (isImage(file.name)) {
      var src = await toBase64(file);
      createImage(src);
    }
  });
};

export const cancelEvent = () => {
  const e = window.event as Event
  e.preventDefault()
}