import type { UserRouter } from '@/api/modules/user/user';
import { getParentPaths, userMenus, findUserRouter } from '@/api/modules/user/utils';

export const defaultRouter: Partial<UserRouter> = {
  path: 'home',
  hidden: false,
  component: 'home',
};
export const currentRouter = ref<string>(defaultRouter.path!);
export const parentRouters = ref<UserRouter[]>([]);

export const listenedRouters = () => {
  const route = useRoute();
  watch(
    route,
    () => {
      const path = route.path.replace('/', '').split('/')[1];
      if (path) {
        const data = getParentPaths(userMenus.value, path);
        parentRouters.value = data;
        const target = findUserRouter(userMenus.value, path);
        if (target) {
          currentRouter.value = target.path;
        }
      }
    },
    {
      deep: true,
      immediate: true,
    },
  );
};
