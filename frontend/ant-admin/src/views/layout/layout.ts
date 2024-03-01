import { getRouters } from '@/api/modules/ink/menu/menu';
import type { UserRouters } from '@/api/modules/ink/menu/types';
export interface Menu {
  key: number | string;
  icon: any;
  label: string;
  title: string;
  children: Menu[];
  path?: string;
}
export const rawMenu = ref<UserRouters[]>([]);
export const collapsed = ref(true);

export const getUserRouters = async () => {
  const { data } = await getRouters();
  if (data.data) {
    rawMenu.value = data.data;
  }
};

export const convert = (source: UserRouters[]): Menu[] => {
  return source.map(item => {
    const target: any = {
      // icon: () => h(HomeFilled),
      label: '',
      title: '',
      path: item.component,
      id: '',
    };
    if (item.hidden) {
      return null;
    }

    if (!item.meta) {
      const title = item.children[0].meta?.title.toLocaleLowerCase() || '';
      const path = item.children[0].path.toLocaleLowerCase() || '/';
      target.title = title;
      target.label = title;
      target.key = path;
      target.path = path;
      target.id = item.children[0].id;
    } else {
      const title = item.meta?.title.toLocaleLowerCase() || '';
      target.title = title;
      target.label = title;
      target.key = item.name?.toLocaleLowerCase();
      target.id = item.id;
      if (item.children && item.children.length > 0) {
        // @ts-ignore
        target.children = convert(item.children);
      }
    }
    return target;
  });
};
export const findMenu = (tree: UserRouters[], id: string | number): undefined | UserRouters => {
  let target: UserRouters | undefined = undefined;
  tree.forEach(e => {
    if (e.id === `${id}`) {
      target = e;
    }
    if (e.children) {
      findMenu(e.children, id);
    }
  });
  return target;
};
export const routerInfo = ref({
  title: '',
  path: '',
});
