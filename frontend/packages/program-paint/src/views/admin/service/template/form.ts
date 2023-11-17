import { ITemplate } from '@/api/service/template/types';
import { SelectOptionData } from '@arco-design/web-vue';
import { ref } from 'vue';

const formObject: ITemplate = {
  templateId: '',
  templateName: '',
  resolutionId: '',
  templateColor: '',
  templateData: null,
  imgSrc: '',
  scale: 0,
  deptId: '',
  share: '0',
  resolution: {
    resolutionId: '',
    width: 0,
    height: 0,
    description: '',
    dpi: 0,
    scale: 0,
    toRotate: 0,
  },
  resolutionDesc: '',
  resolutionWidth: 0,
  resolutionHeight: 0,
  major: '0',
  /* 关联的模板列表 */
  templateList: [
    {
      param: '',
      template: '',
    },
    {
      param: '',
      template: '',
    },
    {
      param: '',
      template: '',
    },
  ],
};

export const form = ref<ITemplate>({
  ...formObject,
});

export function resetForm() {
  form.value = {
    ...formObject,
  };
}
export const orderList = [];
export const paramOptions = [
  {
    label: '促销价',
    value: 'salePrice',
  },
  {
    label: '会员价',
    value: 'memberPrice',
  },
  {
    label: '零售价',
    value: 'retailPrice',
  },
];
export const mojorList = [
  {
    label: '主模板',
    value: '0',
  },
  {
    label: '副模板',
    value: '1',
  },
];
