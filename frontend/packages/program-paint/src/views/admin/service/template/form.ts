
import { ITemplate } from '@/api/service/template/types';
import { ref } from 'vue';


export const form = ref<ITemplate>({
    templateId: "",
    templateName: "",
    templateResolution: "",
    templateColor: "",
    templateData: null,
    imgSrc: "",
    scale: 0,
    deptId: "",
    resolution: {
      resolutionId: "",
      width: 0,
      height: 0,
      description: "",
      dpi: 0,
      scale: 0,
      toRotate: 0,
    },
    resolutionDesc: "",
    resolutionWidth: 0,
    resolutionHeight: 0,
  });
 export  function resetForm() {
    form.value = {
      templateId: "",
      templateName: "",
      templateResolution: "",
      templateColor: "",
      templateData: null,
      imgSrc: "",
      scale: 0,
      deptId: "",
      resolution: {
        resolutionId: "",
        width: 0,
        height: 0,
        description: "",
        dpi: 0,
        scale: 0,
        toRotate: 0,
      },
      resolutionDesc: "",
      resolutionWidth: 0,
      resolutionHeight: 0,
    };
  }
export const orderList =[]
export const searchOptions = [
  {
    label:"模板名称",
    value:"templateName"
  }
]