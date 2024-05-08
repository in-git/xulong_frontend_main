import router from '@/router';

export interface RouterHistory {
  title: string;
  path: string;
  name: string;
  closeable: boolean;
  icon?: any;
}
export const defaultRouterInfo = {
  title: 'Welcome',
  path: '/layout',
  name: 'welcome',
  closeable: false,
};
export const currentTab = ref<string>('welcome');
export const routerKey = ref<boolean>(false);

export const routerHistory = ref<RouterHistory[]>([defaultRouterInfo]);

export const createRouterHistory = (history: RouterHistory) => {
  const isExist = routerHistory.value.find(e => {
    if (e.name === history.name) {
      return true;
    } else {
      return false;
    }
  });

  if (!isExist) {
    routerHistory.value.push(history);
  }
  currentTab.value = history.name;
  router.push({
    name: history.name,
  });
};
export const reloadKey = ref(true);
