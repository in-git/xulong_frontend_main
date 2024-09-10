import type { LabelValueType } from 'ant-design-vue/es/vc-tree-select/interface';
import { queryResolution } from '../data/resolution';

export const getEslResolutionOptions = async () => {
  const options = ref<LabelValueType[]>([]);
  if (options.value.length > 0) {
    return options.value;
  }
  const { data } = await queryResolution();
  options.value = data.data.map(e => {
    return {
      label: e.description,
      value: e.resolutionId,
      ...e,
    };
  });
  return options.value;
};
