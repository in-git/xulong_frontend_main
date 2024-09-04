import { setToken } from '@/store/user/utils';
import { userRouters, type UserRouter } from './user';
import router from '@/router';
import { localComponents } from '@/initial';
import { LocalstorageEnum } from '@/enum/system';

export const getUserRouters = async () => {
  let localRouters = localStorage.getItem(LocalstorageEnum.USER_ROUTERS);
  let routers: UserRouter[] = [];
  const { data } = await userRouters();
  if (!data.data) return;
  if (localRouters) {
    routers = JSON.parse(localRouters);
  } else {
    routers = data.data;
    localStorage.setItem(LocalstorageEnum.USER_ROUTERS, JSON.stringify(routers));
  }
  const filterTree = (data: UserRouter[]) => {
    return data.map(item => {
      if (item.children) {
        filterTree(item.children);
      } else {
        Object.keys(localComponents.value).forEach(e => {
          if (e === item.path) {
            let { path, component } = localComponents.value[e];

            router.addRoute('index', {
              path: `/index/${path}`,
              component,
              name: item.component,
              meta: {
                ...item.meta,
              },
            });
          }
        });
      }
      return item;
    });
  };
  filterTree(routers);
};
export const logoff = () => {
  setToken('');
};
