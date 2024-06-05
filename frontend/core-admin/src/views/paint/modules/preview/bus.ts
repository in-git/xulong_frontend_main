import { saveTpl } from "@/api/service/template/template";
import { currentStage, stageConfig } from "@/data/bus/stage";
import { Message } from "@arco-design/web-vue";
import { ref } from "vue";

export const previewImageSrc = ref();

export const send = async () => {
  const params = {
    stage: stageConfig.value,
    templateList: [],
    lcd: currentStage.value.lcd
  };

  const result = await saveTpl(params, true);
  if (result.code === 200) {
    stageConfig.value.id = result.data.templateId;
    Message.success(result.msg);
  }
};

export const saveTemplate = async () => {
  console.log(stageConfig.value.lcd);

  if (stageConfig.value.lcd) {
    stageConfig.value.id = currentStage.value.id;
  }
  console.log(stageConfig.value.id, currentStage.value);

  const params = {
    stage: stageConfig.value,
    templateList: [],
    lcd: currentStage.value.lcd
  };
  let flag = false;

  if (stageConfig.value.id) {
    flag = true;
  }

  const result = await saveTpl(params, flag);
  if (result.code === 200) {
    Message.success("success");
    stageConfig.value.id = result.data.templateId;
    // Message.success(result.msg);
  }

  /* 添加 */
};
