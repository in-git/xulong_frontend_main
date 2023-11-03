import { INavType } from '@/interface/component/ITabbar';
import { storeToRefs } from 'pinia';
import { systemStore } from './system';

/**
 * 注释: 交换位置
 * 任意两个ID
 *
 * */
export const interchange = (arr: Array<INavType>, id1: string, id2: string) => {
  // eslint-disable-next-line no-use-before-define
  const item1: INavType = findById(arr, id1);
  // eslint-disable-next-line no-use-before-define
  const item: INavType = findById(arr, id2);
  let temp = -1;
  temp = item1.sort;
  item1.sort = item.sort;
  item.sort = temp;
};

const findById = (arr: Array<INavType>, id: string): any => {
  return arr.find((item) => {
    if (item.id === id) {
      return item;
    }
    return null;
  });
};

export const toggleTips = (flag: boolean) => {
  storeToRefs(systemStore()).showTips.value = flag;
};

export const getTableConfig = () => {
  return storeToRefs(systemStore()).tableConfig;
};

export const getLanguage = () => {
  return storeToRefs(systemStore()).language;
};

export const setLanguage = (local: string, message: any) => {
  const store = storeToRefs(systemStore()).language.value;
  store.local = local;

  store.message = message;
};

export const getTheme = () => {
  return storeToRefs(systemStore()).theme;
};
