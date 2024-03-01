import type { Template } from '@/api/modules/ink-screen/template/types';
import { openWin } from '@/data/config/window';
import TemplateFormVue from './TemplateForm.vue';

export const templateObj: Template = {
  templateId: '',
  templateName: '',
  resolutionId: '',
  templateColor: '',
  imgSrc: '',
  share: '0',
  major: '',
  split: '',
  alias: '',
  scale: 0,
  deptId: '',
  createTime: '',
  disable: false,
  goodsList: [],
  resolution: undefined,
  resolutionDesc: '',
  resolutionWidth: 0,
  resolutionHeight: 0,
};

export const templateForm = ref<Template>({
  ...templateObj,
});

export const resetTemplateForm = () => {
  templateForm.value = {
    ...templateObj,
  };
};
export const openTemplateForm = () => {
  openWin({
    component: markRaw(TemplateFormVue),
    title: 'Edit Template',
    id: 'template',
  });
};
