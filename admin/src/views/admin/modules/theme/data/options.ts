import { getLcdResolutionOptions, getThemeDictType } from '@/api/modules/utils/data';

export const themeTypeOptions = ref<any[]>([]);

export const eslResolutionOptions = ref();

export const getOptions = async () => {
  themeTypeOptions.value = await getThemeDictType();
  eslResolutionOptions.value = await getLcdResolutionOptions();
};
