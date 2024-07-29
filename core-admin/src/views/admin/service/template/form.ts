import { ENUM_MAJOR, ITemplate } from "@/api/service/template/types";
import { ref } from "vue";

/* 字段列表 */
export const templateList = [
  {
    param: "salePrice",
    template: ""
  },
  {
    param: "memberPrice",
    template: ""
  },
  {
    param: "stock",
    template: ""
  }
];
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
  templateList
};

export const form = ref<ITemplate>({
  ...formObject
});

export function resetForm() {
  form.value = {
    ...formObject
  };
  formObject.templateList = templateList.map((e) => {
    e.param = "";
    return e;
  });
}
export const orderList = [];
export const paramOptions = [
  {
    label: "促销价",
    value: "salePrice"
  },
  {
    label: "会员价",
    value: "memberPrice"
  },
  {
    label: "库存",
    value: "stock"
  },
  {
    value: "O",
    label: "O"
  },
  {
    value: "F",
    label: "F"
  },
  {
    value: "N",
    label: "N"
  },
  {
    value: "P",
    label: "P"
  },
  {
    value: "C",
    label: "C"
  }
];
export const mojorList = [
  {
    label: "主模板",
    value: "0"
  },
  {
    label: "副模板",
    value: "1"
  }
];
