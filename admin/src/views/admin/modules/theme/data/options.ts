import { DICT_ENUM } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';

export const themeTypeOptions = ref<any[]>([]);
const getThemeDictType = async () => {
  themeTypeOptions.value = await getDictList(DICT_ENUM.THEME_CATEGORY);
};

export const getOptions = () => {
  getThemeDictType();
};
