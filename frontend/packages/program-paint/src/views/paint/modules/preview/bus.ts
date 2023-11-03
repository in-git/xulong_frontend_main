import { shapeList } from '@/data/bus/shapes';
import { stageConfig } from '@/data/bus/stage';
import { Message, Modal } from '@arco-design/web-vue';
import { ref } from 'vue';
import { saveTpl } from '@/api/service/template/template';

export const previewImageSrc = ref();

export const send = async () => {
  const params = {
    stage: stageConfig.value,
    templateList: shapeList.value,
  };
  const result = await saveTpl(params, true);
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
  let flag = false;
  if (stageConfig.value.templateId) {
    flag = true;
  }
  const result = await saveTpl(params, flag);
  if (result.code === 200) {
    Message.success('success');
    stageConfig.value.id = result.data.templateId;
    // Message.success(result.msg);
  }

  /* 添加 */
};
