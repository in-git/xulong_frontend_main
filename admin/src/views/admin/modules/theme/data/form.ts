import type { LcdTheme } from '@/api/modules/lcd/theme';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: LcdTheme = {
  themeId: '',
  themeName: '',
  themeBoard: '',
  deptId: null,
  background: '',
  image: [],
  scale: 0,
  imgSrc: '',
  category: '',
  share: '0',
  major: '0',
};
export const form = ref<LcdTheme>({
  ...formObj,
});

export const formRef = ref();

export const resetForm = () => {
  form.value = {
    ...formObj,
  };
};
export const formRules: Record<keyof LcdTheme, Rule[]> = {
  themeId: [],
  themeName: [],
  themeBoard: [],
  deptId: [],
  width: [],
  height: [],
  background: [],
  image: [],
  scale: [],
  imgSrc: [],
  category: [],
  share: [],
  major: [],
};
