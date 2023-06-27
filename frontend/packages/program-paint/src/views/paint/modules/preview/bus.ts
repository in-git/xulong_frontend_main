import { shapeList } from '@/data/bus/shapes';
import { stageConfig } from '@/data/bus/stage';
import { Message } from '@arco-design/web-vue';
import { ref } from 'vue';
import { previewTpl, saveTpl } from "@/api/service/template/template";

export const previewImageSrc=ref()

export const saveTemplate = async () => {
    const params = {
      stage: stageConfig.value,
      templateList: shapeList.value,
    };
    const result = await saveTpl(params);
    if (result.code === 200) {
      stageConfig.value.id = result.data.templateId;
      Message.success(result.msg);
    }
    /* 添加 */
  };