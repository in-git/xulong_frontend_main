import type { Library } from '@/api/modules/data/library';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: Library = {
  resId: '',
  name: '',
  type: '0',
  lang: '',
  word: '',
  uri: '',
  share: '0',
  md5: '',
  format: '',
  bytes: 0,
  oss: '0',
  status: '0',
  deptId: '',
  sizeId: '',
  createBy: '',
  createTime: '',
  cover: '',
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
