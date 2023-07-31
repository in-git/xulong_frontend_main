import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { Message, Modal } from "@arco-design/web-vue";
import { ref } from "vue";
import { saveTpl } from "@/api/service/template/template";
import { tipsModal } from "../../layout/bus";

export const previewImageSrc = ref();
export const send = async () => {
  stageConfig.value.immediately = true;
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  const result = await saveTpl(params);
  if (result.code === 200) {
    stageConfig.value.id = result.data.templateId;
    Message.success(result.msg);
  }
};

export const saveTemplate = async () => {
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  console.log(stageConfig.value.id);

  const result = await saveTpl(params);
  if (result.code === 200) {
    Message.success("success");
    if (stageConfig.value.id) {
      tipsModal.value = true;
    }
    stageConfig.value.id = result.data.templateId;
    // Message.success(result.msg);
  }

  /* 添加 */
};
