import { saveTpl } from "@/api/service/template/template";
import { currentStage, stageConfig } from "@/data/bus/stage";
import { Message } from "@arco-design/web-vue";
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
  }
};

/**
 * @description: 保存
 */
// export const saveTemplate = async () => {
//   if (stageConfig.value.lcd) {
//     stageConfig.value.id = currentStage.value.id;
//   }
//   const params = {
//     stage: stageConfig.value,
//     templateList: [],
//     lcd: stageConfig.value.lcd
//   };
//   let flag = false;

//   if (stageConfig.value.id) {
//     flag = true;
//   }
//   const result = await saveTpl(params, flag);
//   if (result.code === 200) {
//     Message.success("success");
//     stageConfig.value.id = result.data.templateId;
//   }
// };
