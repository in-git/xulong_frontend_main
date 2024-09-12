import usePageStore from '@/store/pages';
import router from '.';
import { findUserRouter, userMenus } from '@/api/modules/user/utils';

/**
 * @description:必须使用这个方法跳转路由
 * @param {string} path
 */
export const gotoRouter = (path: string, query?: any) => {
  if (router.hasRoute(path)) {
    router.push({
      path: `/index/${path}`,
      query,
    });
    createRouterTab(path);
  }
};

export const createRouterTab = (path: string) => {
  const pageStore = usePageStore();
  const target = findUserRouter(userMenus.value, path);
  const isExist = pageStore.$state.tabs.find(e => {
    if (e.path === path) {
      return e;
    }
  });
  if (target && !isExist) {
    pageStore.$state.tabs.push(target);
  }
};
