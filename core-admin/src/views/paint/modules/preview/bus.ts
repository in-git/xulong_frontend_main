import { saveTpl } from "@/api/service/template/template";
import { stageConfig } from "@/data/bus/stage";
import { Message } from "@arco-design/web-vue";
import { nanoid } from "nanoid";
import { ref } from "vue";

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
    stageConfig.value.id = result.data.templateId;
    Message.success(result.msg);
    stageConfig.value.name = nanoid(8);
  }
};
