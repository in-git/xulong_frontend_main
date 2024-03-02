import { getRouters } from '@/api/modules/ink/menu/menu';
import type { UserRouters } from '@/api/modules/ink/menu/types';
import router from '@/router';

export interface Menu {
  key: number | string;
  icon: any;
  label: string;
  title: string;
  children: Menu[];
  path?: string;
}

export const rawMenu = ref<UserRouters[]>([]);

export const getUserRouters = async () => {
  const { data } = await getRouters();
  if (data.data) {
    rawMenu.value = data.data;

    const createRouters = (data: UserRouters[]) => {
      data.forEach(e => {
        if (!e.meta) {
          createRouters(e.children);
        } else {
          router.addRoute('layout', {
            name: e.component,
            path: e.path,
            component: () => import(`../modules/ink/${e.path}/${e.component}.vue`),
          });
        }
      });
    };
    createRouters(rawMenu.value);
  }
};

export const convert = (source: UserRouters[]): any[] => {
  const _convert = (data: UserRouters[]) => {
    return data.map(e => {
      if (!e.meta) {
        _convert(e.children);
      } else {
        return {
          title: e.meta.title || e.title,
          label: e.meta.title || e.title,
          key: e.name,
        };
      }
    });
  };
  return _convert(source);
};
let target: UserRouters | undefined = undefined;
export const findMenu = (tree: UserRouters[], key: string): undefined | UserRouters => {
  tree.forEach(e => {
    if (e.path === `${key}`) {
      target = e;
    } else if (e.children) {
      findMenu(e.children, key);
    }
  });
  return target;
};

export const routerInfo = ref({
  title: '',
  path: '',
});
