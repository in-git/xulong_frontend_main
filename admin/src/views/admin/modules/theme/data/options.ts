import { getEslResolutionOptions } from '@/api/modules/utils/data';
import { DICT_ENUM } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';

export const themeTypeOptions = ref<any[]>([]);

export const eslResolutionOptions = ref();
const getThemeDictType = async () => {
  themeTypeOptions.value = await getDictList(DICT_ENUM.THEME_CATEGORY);
};

export const getOptions = async () => {
  getThemeDictType();
  eslResolutionOptions.value = await getEslResolutionOptions();
};
