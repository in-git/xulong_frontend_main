import type { GoodsCategory } from '@/api/modules/data/classify';
import type { Rule } from 'ant-design-vue/es/form';

const formObj: GoodsCategory = {
  categoryName: '',
  categoryId: '',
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
