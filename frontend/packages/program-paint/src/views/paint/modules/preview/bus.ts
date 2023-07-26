import { shapeList } from "@/data/bus/shapes";
import { stageConfig } from "@/data/bus/stage";
import { Message, Modal } from "@arco-design/web-vue";
import { ref } from "vue";
import { previewTpl, saveTpl } from "@/api/service/template/template";

export const previewImageSrc = ref();

export const send = () => {
  stageConfig.value.immediately = false;
  Modal.success({
    async onOk() {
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
    },
    title: "已经保存",
    content: "是否立即下发,点击遮罩取消",
  });
};

export const saveTemplate = async () => {
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  const result = await saveTpl(params);
  if (result.code === 200) {
    console.log(!stageConfig.value.id);

    if(stageConfig.value.id){
      send();
    }
    stageConfig.value.id = result.data.templateId;
    // Message.success(result.msg);
  }

  /* 添加 */
};
