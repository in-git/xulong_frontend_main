import router from '@/router';
import { createRouters } from '@/views/layout/layout';

const localComponents: any = import.meta.glob('../../views/modules/*/*/*.vue');
/* load /views/** /*.vue */
export const loadLocalModules = () => {
  Object.keys(localComponents).forEach(key => {
    const match: RegExpMatchArray | null = key.match(/[\w]+(?=.vue)/);
    if (!match) return;
    //组件名
    const prefix = '../../views/modules/';
    function getPathName(path: string) {
      const parts = path.split('/');

      const name = `${parts[0]}-${parts[1]}`;
      const pathName = `${parts[0]}/${parts[1]}`;
      return {
        name,
        path: pathName,
        componentName: parts[2],
      };
    }
    const { path, name, componentName } = getPathName(key.replace(prefix, ''));

    router.addRoute('layout', {
      name,
      path,
      component: () => import(`../../views/modules/${path}/${componentName}`),
    });
  });
};
export const loadMenus = () => {
  try {
    const userData = localStorage.getItem('user');

    const { menus } = JSON.parse(userData!);
    createRouters(menus);
  } catch (error) {}
};
