import type { Publicize } from '@/api/modules/lcd/publicize';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: Publicize = {
  name: '',
  publicizeSize: '',
  materials: [],
  type: '',
  objects: [],
  publishTime: [],
  timeZone: '',
  publishStatus: '1',
  timeType: '',
  week: undefined,
};
export const form = ref({
  ...formObj,
});

export const formRef = ref();

export const resetForm = () => {
  form.value = {
    ...formObj,
  };
};
export const formRules: Record<string, Rule[]> = {};
