import type { LabelValueType } from 'ant-design-vue/es/vc-tree-select/interface';
import { queryResolution } from '../data/resolution';
import { DICT_ENUM, QUERY_SCOPE } from '@/enum/system';
import { getDictList } from '@/utils/common/dict';
import { queryLibrarySize } from '../data/library.size';
import type { LabeledValue } from 'ant-design-vue/es/select';
import { listStore, queryStore } from '../auth/store';
import { fetchOptions } from '@/utils/common/bin';
import { queryCategory } from '../data/classify';
import { queryStation } from '../esl/station';

const eslResolutionOptions = ref<LabeledValue[]>([]);
const lcdResolutionOptions = ref<LabeledValue[]>([]);
const themeTypeOptions = ref<LabeledValue[]>([]);
const storeOptions = ref<LabeledValue[]>([]);
const productClassifyOptions = ref<LabeledValue[]>([]);
const stationOptions = ref<LabeledValue[]>([]);

export const getEslResolutionOptions = async () => {
  const { data } = await queryResolution();
  return fetchOptions(eslResolutionOptions, {
    labelKey: 'description',
    valueKey: 'resolutionId',
    rows: data.data,
  });
};

export const getProductClassifyOptions = async () => {
  const { data } = await queryCategory();
  return fetchOptions(productClassifyOptions, {
    labelKey: 'storeName',
    valueKey: 'id',
    rows: data.rows,
  });
};
export const getLcdResolutionOptions = async () => {
  const { data } = await queryLibrarySize();
  return fetchOptions(lcdResolutionOptions, {
    labelKey: 'sizeDesc',
    valueKey: 'sizeId',
    rows: data.data,
  });
};

export const getThemeDictType = async () => {
  const themeTypeOptions = ref<LabelValueType[]>([]);
  if (themeTypeOptions.value.length > 0) {
    return themeTypeOptions.value;
  }
  themeTypeOptions.value = await getDictList(DICT_ENUM.THEME_CATEGORY);

  return themeTypeOptions.value;
};

export const getStoreOptions = async () => {
  const { data } = await listStore({ pageNum: 1, pageSize: 100, scope: QUERY_SCOPE.ALL });
  return fetchOptions(storeOptions, {
    labelKey: 'storeName',
    valueKey: 'id',
    rows: data.rows,
  });
};

export const getStationOptions = async () => {
  const { data } = await queryStation();
  return fetchOptions(stationOptions, {
    labelKey: 'storeName',
    valueKey: 'id',
    rows: data.data,
  });
};

export {
  eslResolutionOptions,
  lcdResolutionOptions,
  themeTypeOptions,
  storeOptions,
  stationOptions,
  productClassifyOptions,
};
