import { EMAJOR, ITemplate } from "@/api/service/template/types";
import { ref } from "vue";

/* 字段列表 */
export const getFiledList = () => {
  return [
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
    },
    {
      param: "stock",
      template: "",
      title: "库存"
    },
    {
      param: "O",
      template: "",
      title: "O"
    },
    {
      param: "F",
      template: "",
      title: "F"
    },
    {
      param: "N",
      template: "",
      title: "N"
    },
    {
      param: "P",
      template: "",
      title: "P"
    },
    {
      param: "C",
      template: "",
      title: "C"
    }
  ];
};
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
  major: EMAJOR.MAIN,
  /* 关联的模板列表 */
  templateList: getFiledList()
};

export const form = ref<ITemplate>({
  ...formObject
});

export function resetForm() {
  formObject.templateList = getFiledList();
  form.value = {
    ...formObject
  };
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
