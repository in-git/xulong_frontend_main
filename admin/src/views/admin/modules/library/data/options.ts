import { DICT_ENUM } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';
import type { LabeledValue } from 'ant-design-vue/es/select';

export const typeOptions = ref<LabeledValue[]>([]);

export const getOptions = async () => {
  typeOptions.value = await getDictList(DICT_ENUM.MATERIAL_CATEGORY);
  console.log(typeOptions.value);
};
