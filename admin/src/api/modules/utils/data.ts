import type { LabelValueType } from 'ant-design-vue/es/vc-tree-select/interface';
import { queryResolution } from '../data/resolution';
import { DICT_ENUM } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';
import { librarySizeList } from '../data/library.size';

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

export const getLcdResolutionOptions = async () => {
  const options = ref<LabelValueType[]>([]);
  if (options.value.length > 0) {
    return options.value;
  }
  const { data } = await librarySizeList({ pageSize: 30, pageNum: 1 });
  options.value = data.rows.map(e => {
    return {
      label: e.sizeDesc,
      value: e.sizeId,
      ...e,
    };
  });
  options.value.unshift({
    label: '所有',
    value: '',
  });
  return options.value;
};
export const getThemeDictType = async () => {
  const options = ref<LabelValueType[]>([]);
  if (options.value.length > 0) {
    return options.value;
  }
  options.value = await getDictList(DICT_ENUM.THEME_CATEGORY);
  return options.value;
};
