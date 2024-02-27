import router from '@/router';

const localComponents: any = import.meta.glob('../../views/modules/*/*.vue');
/* load /views/** /*.vue */
export const loadLocalModules = () => {
  Object.keys(localComponents).forEach(key => {
    const match: RegExpMatchArray | null = key.match(/[\w]+(?=.vue)/);
    if (!match) return;
    //组件名
    const name: string = match[0].toLocaleLowerCase();

    router.addRoute('layout', {
      name,
      path: name,
      component: () => import(`../../views/modules/${name}/${name}.vue`),
    });
  });
};
