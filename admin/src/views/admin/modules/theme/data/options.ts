import { getLcdResolutionOptions } from '@/api/modules/utils/data';
import { getThemeDictType } from '@/api/modules/utils/dict.data';

export const themeTypeOptions = ref<any[]>([]);

export const eslResolutionOptions = ref();

export const getOptions = async () => {
  themeTypeOptions.value = await getThemeDictType();
  eslResolutionOptions.value = await getLcdResolutionOptions();
};
