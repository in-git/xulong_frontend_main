import usePageStore from '@/store/pages';
import router from '.';
import { findUserRouterByPath, userMenus } from '@/api/modules/user/utils';

/**
 * @description:
 * @param {string} path
 * @return {*}
 */
export const gotoRouter = (path: string) => {
  if (router.hasRoute(path)) {
    router.push(`/index/${path}`);
    createRouterTab(path);
  }
};

export const createRouterTab = (path: string) => {
  const pageStore = usePageStore();
  const target = findUserRouterByPath(userMenus.value, path);
  const isExist = pageStore.$state.tabs.find(e => {
    if (e.path === path) {
      return e;
    }
  });
  if (target && !isExist) {
    pageStore.$state.tabs.push(target);
  }
};
