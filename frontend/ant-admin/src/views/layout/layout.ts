import { getRouters } from '@/api/modules/auth/menu/menu';
import type { UserRouters } from '@/api/modules/auth/menu/types';
import { getIcon } from '@/data/config/system';
import router from '@/router';
import { useAuthStore } from '@/store/auth/auth';
import { defaultRouterInfo, type RouterHistory } from './tabs/tabs';

export interface Menu {
  key: number | string;
  icon: any;
  label: string;
  title: string;
  children: Menu[];
  path?: string;
  type?: 'M' | 'C';
}
export interface RouterMeta {
  path: string;
  title: string;
  icon?: any;
  key: string;
}
export const rawMenu = ref<UserRouters[]>([]);
export const menuList = ref<Menu[]>([]);
export const createRouters = (data: UserRouters[]) => {
  data.forEach(e => {
    if (!e.meta || (e.children && e.children.length > 0)) {
      createRouters(e.children);
    } else {
      if (e.component && !router.hasRoute(e.component) && e.path) {
        const [module, name] = e.component.split('/');
        router.addRoute('layout', {
          name: e.name,
          path: e.component,
          component: () => import(`../modules/${module}/${name}/${name}.vue`),
          meta: {
            ...e.meta,
          },
        });
      }
    }
  });
};

export const getUserRouters = async () => {
  const authStore = useAuthStore();
  const menus = authStore.$state.menus;
  if (menus.length === 0) {
    const { data } = await getRouters();
    authStore.$state.menus = data.data || [];
  }
  rawMenu.value = authStore.$state.menus;
  createRouters(rawMenu.value);
};

export const convert = (source: UserRouters[]): any[] => {
  const _convert = (data: UserRouters[]) => {
    return data.map(e => {
      if (!e.meta) {
        _convert(e.children);
      } else {
        if (e.children && e.children.length > 0) {
          return {
            title: e.meta.title || e.title,
            label: e.meta.title || e.title,
            icon: h(getIcon(e.meta?.icon)),
            key: e.name,
            children: convert(e.children),
          };
        }
        return {
          title: e.meta.title || e.title,
          label: e.meta.title || e.title,
          key: e.name,
          icon: h(getIcon(e.meta?.icon)),
        };
      }
    });
  };
  return _convert(source);
};

let target: UserRouters | undefined = undefined;

export const findMenu = (
  tree: UserRouters[],
  key: string,
  objKey = 'path',
): undefined | UserRouters => {
  tree.forEach((e: any) => {
    if (e[objKey] === `${key}`) {
      target = e;
    } else if (e.children) {
      findMenu(e.children, key);
    }
  });
  return target;
};

export const routerInfo = ref<RouterHistory>(defaultRouterInfo);
