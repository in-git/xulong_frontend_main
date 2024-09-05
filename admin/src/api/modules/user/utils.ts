import { getToken, setToken } from '@/store/user/utils';
import { getDetails, getUserProfile, userRouters, type UserRouter } from './user';
import router from '@/router';
import { localComponents } from '@/initial';
import { LocalstorageEnum } from '@/enum/system';
import useUserStore from '@/store/user';

export const userMenus = ref<UserRouter[]>([]);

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
  userMenus.value = routers;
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

/* User Logout */
export const logoff = () => {
  setToken('');
  localStorage.setItem(LocalstorageEnum.LANG, 'en');
  router.push('/login');
};

export const getProfile = async () => {
  const token = getToken();
  if (token) {
    const { data } = await getUserProfile();
    const store = useUserStore();
    store.$state.userInfo = data.data.user;
    localStorage.setItem(LocalstorageEnum.LANG, data.data.user.lang);
  }
};

interface AccountInfo {
  logo: string;
  title: string;
}
export const getAccountInfo = async (): Promise<AccountInfo> => {
  const { data } = await getDetails();
  const info: AccountInfo = JSON.parse(data.data);
  document.title = info.title;
  return info;
};
export const getParentPaths = (root: UserRouter[], targetPath: string): string[] => {
  // 递归搜索树形结构中的路径
  function findPath(node: UserRouter, path: string): string[] | null {
    if (node.path === path) {
      return [node.path];
    }

    for (const child of node.children) {
      const result = findPath(child, path);
      if (result) {
        return [node.path, ...result];
      }
    }

    return null;
  }

  // 在树的每一个根节点下查找路径
  for (const node of root) {
    const result = findPath(node, targetPath);
    if (result) {
      return result;
    }
  }

  return [];
};
export const findUserRouterByPath = (root: UserRouter[], targetPath: string): UserRouter | null => {
  const find = (nodes: UserRouter[]): UserRouter | null => {
    if (!nodes) return null;
    for (const node of nodes) {
      if (node.path === targetPath) {
        return node;
      }
      const childResult = find(node.children);
      if (childResult) {
        return childResult;
      }
    }
    return null;
  };

  return find(root);
};
