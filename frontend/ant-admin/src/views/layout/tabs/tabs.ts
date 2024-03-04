import router from '@/router';

export interface RouterHistory {
  title: string;
  path: string;
  name: string;
  closeable: boolean;
  icon?: any;
}

export const currentTab = ref<string>('welcome');
export const routerHistory = ref<RouterHistory[]>([
  {
    title: 'Welcome',
    path: '/layout',
    name: 'welcome',
    closeable: false,
  },
]);
export const createRouterHistory = (history: RouterHistory) => {
  const isExist = routerHistory.value.find(e => {
    if (e.name === history.name) {
      return true;
    } else {
      return false;
    }
  });
  console.log(isExist);

  if (!isExist) {
    routerHistory.value.push(history);
  }
  currentTab.value = history.name;
  router.push({
    name: history.name,
  });
};
