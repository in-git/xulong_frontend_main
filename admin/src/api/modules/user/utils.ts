import { getToken, setToken } from '@/store/user/utils';
import { getDetails, getUserProfile, userRouters, type UserRouter } from './user';
import router from '@/router';
import { localComponents } from '@/initial';
import { LocalstorageEnum } from '@/enum/system';
import useUserStore from '@/store/user';
import { Modal } from 'ant-design-vue';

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
  Modal.confirm({
    title: '将会清空所有信息',
    onOk() {
      setToken('');
      localStorage.setItem(LocalstorageEnum.LANG, 'en');
      router.push('/login');
    },
  });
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
  document.title = info?.title || 'ESL';
  return info;
};
export const getParentPaths = (data: UserRouter[], path: string): UserRouter[] => {
  if (!data) return [];
  const findParent = (nodes: UserRouter[], targetPath: string): UserRouter[] => {
    for (const node of nodes) {
      if (node.path === targetPath) {
        return [node];
      }
      if (node.children?.length > 0) {
        const result = findParent(node.children, targetPath);
        if (result.length > 0) {
          return [node, ...result];
        }
      }
    }
    return [];
  };

  return findParent(data, path);
};

export const findUserRouter = (
  root: UserRouter[],
  target: string,
  key: 'path' | 'id' = 'path',
): UserRouter | null => {
  const find = (nodes: UserRouter[]): UserRouter | null => {
    if (!nodes) return null;
    for (const node of nodes) {
      if (node[key] === target) {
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
