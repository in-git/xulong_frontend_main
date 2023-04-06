import { INavType } from "@/interface/component/ITabbar";
import { storeToRefs } from "pinia";
import { systemStore } from "./system";
/**
 * todo: 获取左边的导航
 *
 * */
export const getLeftNav = () => {
  return storeToRefs(systemStore()).leftNav.value.sort((a, b) => {
    return a.sort - b.sort;
  });
};
/**
 * todo: 获取右边的导航
 *
 * */
export const getRightNav = () => {
  return storeToRefs(systemStore()).rightNav.value.sort((a, b) => {
    return a.sort - b.sort;
  });
};

/**
 * todo: 从左边拖拽到右边的行为
 *
 * */
export const addRightNav = (item: INavType) => {
  var right = storeToRefs(systemStore()).rightNav;
  var canDelete = delLeftNavById(item.id);
  if (canDelete) {
    right.value.push(item);
  }
  /* 切换组件，将当前组件设为默认状态 */
};

/**
 * todo: 从右边拖拽到左边的行为
 *
 * */
export const addLeftNav = (item: INavType) => {
  var left = storeToRefs(systemStore()).leftNav;
  var canDelete = delRightNavById(item.id);
  if (canDelete) {
    left.value.push(item);
  }
};
/**
 * todo: 根据ID删除左边的导航，
 *
 * */
export const delLeftNavById = (id: string) => {
  var left = storeToRefs(systemStore()).leftNav;
  /* 如果小于一个不准删除 */
  if (left.value.length == 1) return false;
  left.value = left.value.filter((e) => {
    return e.id !== id;
  });
  return true;
};

/**
 * todo: 根据ID删除右边的导航
 *
 * */
export const delRightNavById = (id: string) => {
  var right = storeToRefs(systemStore()).rightNav;
  if (right.value.length == 1) return false;
  right.value = right.value.filter((e) => {
    return e.id !== id;
  });
  return true;
};

/**
 * todo: 交换位置
 * 任意两个ID
 *
 * */
export const interchange = (arr: Array<INavType>, id1: string, id2: string) => {
  let item1: INavType = findById(arr, id1);
  let item: INavType = findById(arr, id2);
  let temp = -1;
  temp = item1.sort;
  item1.sort = item.sort;
  item.sort = temp;
};

/**
 * todo:
 *
 * */
const findById = (arr: Array<INavType>, id: string): any => {
  return arr.find((item) => {
    if (item.id === id) {
      return item;
    }
  });
};

export const toggleTips = (flag: boolean) => {
  storeToRefs(systemStore()).showTips.value = flag;
};

export const getTableConfig = () => {
  return storeToRefs(systemStore()).tableConfig;
};

export const getLanguage = () => {
  return storeToRefs(systemStore()).language.value;
};

export const setLanguage = (local: string, message: any) => {
  const store = storeToRefs(systemStore()).language.value;
  store.local = local;
  store.message = message;
};
