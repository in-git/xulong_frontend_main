import { ITemplate } from "@/api/service/template/types";
import { defaultTemplateOptions, defaultTemplateParamsOptions } from "@/data/system/options";
import { ENUM_MAJOR } from "@/enum/system.enum";

const formObject: ITemplate = {
  templateId: "",
  templateName: "",
  resolutionId: "",
  templateColor: "",
  templateData: null,
  imgSrc: "",
  scale: 0,
  deptId: "",
  share: "0",
  resolution: {
    resolutionId: "",
    width: 0,
    height: 0,
    description: "",
    dpi: 0,
    scale: 0,
    toRotate: 0
  },
  resolutionDesc: "",
  resolutionWidth: 0,
  resolutionHeight: 0,
  major: ENUM_MAJOR.MAIN,
  /* 关联的模板列表 */
  templateList: [...defaultTemplateParamsOptions],
  times: 0,
  light: ""
};

export const form = ref<ITemplate>({
  ...formObject
});

export function resetForm() {
  formObject.templateList = [...defaultTemplateParamsOptions];
  form.value = {
    ...formObject
  };
}
export const orderList = [];
export const paramOptions = ref([...defaultTemplateOptions]);
export const majorList = [
  {
    label: "主模板",
    value: "0"
  },
  {
    label: "副模板",
    value: "1"
  }
];
