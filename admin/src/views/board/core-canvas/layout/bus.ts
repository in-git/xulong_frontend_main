import { toText, toBase64 } from '@/utils/file/file';
import { currentStage, stageConfig } from '../data/stage';
import type { IShapeProps } from '../types/IShape';
import type { IStage } from '../types/IStage';
import { createImage } from '../utils/shape.create';
import { isImage } from '../utils/dom.utils';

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
    const templateFile = JSON.parse(e.dataTransfer.getData('template-data'));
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

      stageConfig.value = data;
      currentStage.value = data.subs[0]!;
      stageConfig.value.w = currentStage.value.w;
      stageConfig.value.h = currentStage.value.h;
      stageConfig.value.id = '';
    } catch (error) {
      // 没有导入正确的数据
    }
  }
  Array.from(files).forEach(async file => {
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
