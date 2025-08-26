import { saveTpl } from "@/api/service/template/template";
import { stageConfig } from "@/views/paint/modules/data/stage";

export const previewImageSrc = ref();
/**
 * @description: 下发保存
 */
export const send = async (immediately = false) => {
  const params = {
    stage: stageConfig.value,
    templateList: [],
    lcd: stageConfig.value.lcd
  };

  const result = await saveTpl(params, immediately);
  if (result.code === 200) {
    const id = result.data.templateId || result.data.componentId;
    stageConfig.value.id = id;
  }
};
